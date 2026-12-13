# TriageTag

TriageTag helps maintainers triage new GitHub issues. When someone opens an issue, it works out within seconds whether the
issue is a likely duplicate, which labels fit, which details the reporter left out, whether a similar issue was already fixed
in a later version, and what a reply could say based on the project's docs. **It doesn't post anything on GitHub**: the
maintainer reads the report and copies what they want.

Built with Java 21, Spring Boot 4, Kafka, PostgreSQL + pgvector, Claude Haiku 5.5 and k3s.

**Live: [triagetag.dev](https://triagetag.dev)** · [Install the GitHub App](https://github.com/apps/triagetag-sai/installations/new) · [Example report](https://triagetag.dev/app.html?repo=spring-projects/spring-boot&number=52465)

**Write-up:** [I built an AI tool that spots duplicate GitHub issues: results from Spring, Keycloak and QuestDB](https://dev.to/g01san/i-built-triagetag-an-ai-assistant-that-takes-the-busywork-out-of-github-issue-triage-5ff4) (what it got right, and what it got wrong)

> The site runs on one AWS VM (Sydney). If a link is slow to open, give it a few seconds.

| Home (light) | A report | Home (dark) |
|---|---|---|
| ![Home page, light mode](docs/images/home-light.png) | ![A triage report for spring-boot #52465](docs/images/report.png) | ![Home page, dark mode](docs/images/home-dark.png) |

## Install and use

**Install** (once per repository):

1. Open **[Install the GitHub App](https://github.com/apps/triagetag-sai/installations/new)** and sign in to GitHub.
2. Choose the account or organisation that owns the repository.
3. Choose **Only select repositories**, pick one or more **public** repositories, and click **Install**.
   The app only asks for Issues (read and write) and Metadata (read). Reports are public (anyone can view them on
   triagetag.dev, no login), so private repositories are skipped.
4. Wait while TriageTag loads the repository's past issues: a few minutes for a small repository, about 18 minutes for
   Spring Boot's 43,810 issues. From then on, every new issue gets a report.

**Use** (for each new issue):

1. Open [triagetag.dev/app.html](https://triagetag.dev/app.html).
2. Pick your repository in the **Repository** list. Type in **Search titles**, or enter an **Issue number**, to find an issue.
3. Click the issue. Its report shows:
   - the closest earlier issues, with a similarity score, and whether Claude thinks the top one is the same problem;
   - suggested labels;
   - missing details (version, steps, expected vs actual, logs);
   - for Spring Boot, whether a similar issue was already fixed and in which version;
   - a draft reply that links only to real docs or issues.
4. Click **Copy reply** (or **Copy "Duplicate of #…"**), edit it if needed, and paste it into the issue on GitHub.
   (Automatic comments are off by default; to turn them on for a repository, see
   [Public comments](#public-comments-off-by-default).)

## Public comments (off by default)

TriageTag never posts on GitHub unless the operator (whoever runs the server) switches it on for a repository. There is
deliberately no button or API for it:

1. Give the server the GitHub App's identity: set `GITHUB_APP_ID` and the App's private key (`GITHUB_APP_PRIVATE_KEY_FILE`
   for `deploy/vm-setup.sh`, or `GITHUB_APP_PRIVATE_KEY_PATH` locally). Without them, the app can't post at all.
2. Turn it on for one repository with SQL on the VM (repository name in lower case):
   ```bash
   sudo k3s kubectl -n triage exec -it postgres-0 -- psql -U copilot -d triage \
     -c "INSERT INTO repo_setting VALUES ('owner/repo', 'SUGGEST')"
   ```
   To turn it off again: `DELETE FROM repo_setting WHERE repo = 'owner/repo'`.

Even then, it posts **at most one comment per issue**, and only when the issue is open and from someone outside the team, it
isn't one of the team's own bookkeeping copies, the top match is **90% or more similar**, and Claude agrees it's the same
problem.

## The problem

Maintainers of big open-source projects spend much of their time on triage. Is this a duplicate? Which version is it? Is
there a stack trace? Is it already fixed? Which doc page answers it? Spring Boot alone has over 43,000 issues, GitHub search
matches keywords, and new reporters describe the same bug in different words.

## How it works

The work is split in two: a **receiver** that answers GitHub at once, and a **worker** that does the slow part in the
background. Kafka sits between them.

**Architecture.** Everything runs on one AWS VM inside k3s (a small Kubernetes). Traefik is the front door and holds the
Let's Encrypt certificate.

```mermaid
flowchart LR
  GH["GitHub<br/>(repo with the App installed)"]
  U["Maintainer's browser"]
  subgraph VM["AWS EC2 VM, k3s"]
    TR["Traefik<br/>HTTPS, public paths only"]
    API["Spring Boot app<br/>webhook receiver + REST + pages"]
    PG[("PostgreSQL 16<br/>+ pgvector")]
    K[["Kafka topic<br/>issue-events, 3 partitions"]]
    W["Triage worker<br/>3 Kafka consumers<br/>+ MiniLM in-process"]
  end
  C["Claude Haiku 5.5<br/>via LangChain4j"]
  GQL["GitHub GraphQL"]

  GH -->|"issues webhook, HMAC-signed"| TR
  U -->|"triagetag.dev"| TR
  TR --> API
  API -->|"1 transaction: delivery id + outbox row"| PG
  PG -->|"outbox relay"| K
  K --> W
  W -->|"vectors, nearest earlier issues, labels, doc sections, triage_report"| PG
  W -->|"2 narrow questions + draft reply"| C
  W -->|"fixed in which version?"| GQL
  W -.->|"comment mode, off by default"| GH
```

**One issue, step by step.** The same system, as the calls happen in order:

```mermaid
sequenceDiagram
    autonumber
    participant GH as GitHub
    participant R as Webhook receiver
    participant K as Postgres outbox → Kafka
    participant W as Triage worker
    participant M as MiniLM (in the app)
    participant V as Postgres + pgvector
    participant C as Claude Haiku 5.5
    participant UI as triagetag.dev

    GH->>R: issue opened (webhook, HMAC-signed)
    R->>K: save event + outbox row (one transaction)
    R-->>GH: 202 Accepted (~7 ms)
    K->>W: issue event (Kafka, keyed by issue)
    W->>M: issue text
    M-->>W: 384 numbers
    W->>V: nearest earlier issues + doc sections (HNSW)
    V-->>W: top matches with scores, doc sections
    W->>C: same problem? (only if ≥ 90%) · what's missing? · draft reply
    C-->>W: strict JSON answers + draft
    W->>V: save triage_report
    UI->>V: maintainer opens the report
```

**Walking through a real issue.** Someone opens
[spring-boot #52465](https://github.com/spring-projects/spring-boot/issues/52465), "Caffeine cache auto-configuration
ignores an AsyncCacheLoader bean in 4.2".

1. **Receive.** GitHub sends an `issues` webhook to `POST /webhooks/github`. The receiver checks the HMAC-SHA256 signature
   (so only GitHub can send events), then saves the event and an **outbox** row in one Postgres transaction and answers
   GitHub straight away (7 ms typical; GitHub allows 10 s).
2. **Queue.** A relay copies outbox rows to the Kafka topic `issue-events`, keyed by issue so events for one issue stay in
   order. If Kafka is down, events wait safely in the outbox.
3. **Embed.** The worker reads the event, stores the issue, and turns its title and body into a vector of 384 numbers with
   all-MiniLM-L6-v2, a small model that runs inside the app (no API call, no cost).
4. **Find similar issues.** pgvector's HNSW index finds the closest vectors among **earlier issues of the same repository**
   (cosine similarity). Top match: [#51843](https://github.com/spring-projects/spring-boot/issues/51843) "Expose Caffeine
   async cache mode via a configuration property", **85%**.
5. **Check the top match.** 85% is a **medium** match (75–90%), so the report shows it for the maintainer to judge. Only
   at **90% or more** does Claude get a narrow question with a strict JSON answer, "same root problem?", and only a "yes"
   marks it as a likely duplicate. (When this issue was scored at a lower bar, Claude said **no**: #51843 asks for a new
   property, #52465 reports a bean being ignored. That is why the bar is strict.) Every Claude call counts against a daily
   token budget.
6. **Labels and missing details.** The 10 closest issues vote on labels (no AI). Claude is asked what the
   reporter left out: here, **logs or a stack trace**.
7. **Draft reply (RAG).** The same vector search finds the closest Spring Boot doc section (Caffeine caching). Claude writes
   a short reply that may link only to that page and to #51843. With no relevant source, there is no draft.
8. **Show.** The report is saved and appears on triagetag.dev a few seconds after the issue was opened. Nothing is posted
   on GitHub; the maintainer copies what they want.

## Results

- **Finds the original more often than keyword search.** I replayed 833 duplicates that Spring Boot maintainers had
  confirmed, each searched as if it had just been opened. The original was in the top 3 for **46%** of them, against **27%**
  with keyword search.
- **Doesn't post wrong comments.** Only about 4% of new issues are duplicates, so even with Claude's check most automatic
  "duplicate" comments would be wrong. That's why TriageTag only suggests, and never comments on GitHub by default.
- **Fast and stable.** GitHub's webhook is answered in 7 ms (p95 13 ms) under a 500-issue burst. Reports keep coming when
  Kafka or Postgres goes down and comes back.
- **Cheap.** About $0.001 per report.

- **Tried on 5 other Java projects.** Read-only, on the 10 newest issues of LangChain4j, Spring AI, Spring Security,
  Quarkus and Keycloak, checked by hand, mistakes included: [outreach results](docs/outreach/README.md).

Details: [replay](docs/m3-results.md), [false alarms](docs/m4-results.md), [hand-scored reports](docs/m4-scoring.md),
[load and failure tests](docs/stability-report.md).

## What it costs to run

| Item | Cost |
|---|---|
| Server (AWS EC2 m7i-flex.large: 2 vCPUs, 8 GB) | about $2.40 a day, about $72 a month |
| Claude Haiku 5.5 | about $0.0001 to $0.001 per report; capped at 200,000 tokens a day (about $0.10 a day) |
| Domain (triagetag.dev) | $12.20 a year |
| Embeddings, similar-issue search, labels | $0 (the model runs inside the app) |
| **Total, running all month** | **about $76 a month** |

## Run locally

You need Java 21 and Docker (I use Colima on a Mac). Maven comes with the repository (`./mvnw`).

1. Clone the repository:
   ```bash
   git clone https://github.com/SaiSankethG/TriageTag.git && cd TriageTag
   ```
2. Start Docker and the databases. Postgres + pgvector runs on host port **5433** (database `triage`), so it doesn't clash
   with a local Postgres; Kafka runs on 9092.
   ```bash
   colima start
   docker-compose up -d
   ```
3. Set the secrets as environment variables (they are never read from files). The app starts without them; the admin
   token and GitHub token are needed for steps 6 and 7. Without `ANTHROPIC_API_KEY`, a rule-based stand-in LLM is used and
   the page says so.
   ```bash
   export TRIAGE_ADMIN_TOKEN=$(openssl rand -hex 32)   # for admin calls
   export GITHUB_TOKEN=...                             # loading issues from GitHub (read-only token)
   export ANTHROPIC_API_KEY=...                        # optional: real Claude calls
   export GITHUB_WEBHOOK_SECRET=...                    # optional: receiving GitHub webhooks
   ```
4. Start the app. Flyway creates the database schema on the first run.
   ```bash
   ./mvnw spring-boot:run
   ```
5. Check it's up (expect `"status":"UP"`), then open http://localhost:8080/ (home) or http://localhost:8080/app.html (reports).
   ```bash
   curl localhost:8080/actuator/health
   ```
6. Load a repository. For Spring Boot, run these in order:
   ```bash
   curl -X POST -H "X-Admin-Token: $TRIAGE_ADMIN_TOKEN" localhost:8080/backfill/spring-projects/spring-boot              # issues (~12 min)
   curl -X POST -H "X-Admin-Token: $TRIAGE_ADMIN_TOKEN" localhost:8080/backfill/spring-projects/spring-boot/duplicates   # answer key (~19 min)
   curl -X POST -H "X-Admin-Token: $TRIAGE_ADMIN_TOKEN" localhost:8080/embeddings/spring-projects/spring-boot            # embeddings (~6 min)
   curl -X POST -H "X-Admin-Token: $TRIAGE_ADMIN_TOKEN" localhost:8080/docs/spring-projects/spring-boot                  # docs (~15 s)
   ```
   For any other repository, one call queues the whole job (issues, embeddings, docs), and the second shows its progress:
   ```bash
   curl -X POST -H "X-Admin-Token: $TRIAGE_ADMIN_TOKEN" localhost:8080/repo-jobs/spring-projects/spring-petclinic
   curl localhost:8080/repos/spring-projects/spring-petclinic/job
   ```
7. Make a report, or run the replay that produced the results above:
   ```bash
   curl -X POST -H "X-Admin-Token: $TRIAGE_ADMIN_TOKEN" localhost:8080/reports/spring-projects/spring-boot/52529   # one report
   curl -X POST -H "X-Admin-Token: $TRIAGE_ADMIN_TOKEN" localhost:8080/eval/spring-projects/spring-boot            # replay (~3 min)
   ```
8. Run the tests (307; Testcontainers starts its own Postgres and Kafka):
   ```bash
   ./mvnw test
   ```

**Admin calls.** Anything that changes data or spends tokens (backfill, embeddings, docs, eval, repo jobs, `POST /reports`)
needs the `X-Admin-Token` header. Without `TRIAGE_ADMIN_TOKEN` set, these calls answer 503; with a wrong token, 401. Reading
(the Reports page, `GET /reports`, search) and the GitHub webhook (it has its own HMAC check) don't need it. On the Reports
page, **Create report** appears only after you paste the token into the **Admin** box; it stays in that browser tab only.

**Repositories and limits.** Installing the GitHub App on a repository queues the same "Add repository" job as step 6. Jobs
run one at a time in the background. Private repositories are skipped, and their issue webhooks are ignored, so nothing private
reaches the public reports through GitHub. The operator's own admin calls (`/backfill`, `/repo-jobs`) don't check this, so
don't point them at a private repository. Two report parts are Spring Boot-only and set per repository: reference docs
(`triage.docs.sources`) and the "already fixed?" hint (`triage.fixed-hint.repos`, which reads the reporter's Spring Boot
version). Other repositories show "Not available for this repository" for those parts.

## Deploy

- **Image:** `./mvnw spring-boot:build-image` (Buildpacks, Java 21; linux/arm64 by default, add `-Dimage.platform=linux/amd64`
  for Intel VMs).
- **Kubernetes:** `deploy/k3s/` has Postgres and Kafka StatefulSets, the app with startup, liveness and readiness probes, an
  HTTPS Ingress that routes only the public paths, and a nightly `pg_dump` CronJob.
- **Scripts:**
  - `deploy/bundle.sh` (Mac): packs the image, data and manifests. No secrets.
  - `deploy/vm-setup.sh` (VM, first time): firewall, k3s, Secrets from environment variables, restore, HTTPS with Let's
    Encrypt or a Cloudflare Tunnel, then `scripts/smoke-test.py`.
  - `deploy/update.sh` (VM, later): loads a new image or moves to a new domain. No secrets typed again.

**One request, hop by hop.** A maintainer opens the report for spring-boot #52465; the page's JavaScript fetches
`GET /reports/spring-projects/spring-boot/52465`. The same pod serves the page and the JSON.

```mermaid
sequenceDiagram
  autonumber
  participant B as Browser
  participant T as Traefik (k3s ingress)
  participant A as triage-app pod
  participant P as postgres-0 pod
  B->>T: HTTPS to 32.236.178.230:443 (Cloudflare DNS, AWS security group allows 443)
  T->>T: TLS ends (Let's Encrypt), Ingress allows /reports
  T->>A: Service triage-app:80 to pod port 8080
  A->>A: AdminTokenFilter lets GET through, ReportController
  A->>P: read triage_report for issue 52465 (Service postgres:5432)
  P-->>A: report row
  A-->>B: 200 JSON, app.html draws the report
```

A path with no Ingress rule, like `/admin.html`, gets a 404 from Traefik and never reaches the app. Admin use goes
through an SSH tunnel and `kubectl port-forward`.

Full steps: [docs/m5-report.md](docs/m5-report.md), STOP B. Live since 4 Dec 2026 on AWS EC2 (Sydney) at
https://triagetag.dev.

## How it compares

AI issue triage isn't new. [Dosu](https://github.com/apps/dosubot) offers auto-labelling, deduplication and answers from a
knowledge base for open-source repos, and the [GitHub Copilot app's Automations](https://awesome-copilot.github.com/learning-hub/using-automations-in-copilot-app/)
include an issue-triage template that runs a Copilot agent when an issue is opened or on a schedule. TriageTag is a portfolio
project, not a competitor. What it adds is what those tools don't publish:

- **Measured quality.** Recall against 833 maintainer-confirmed duplicates (with a keyword baseline) and false-alarm rates on
  non-duplicates, so the default (suggest only, never auto-comment) follows from the data.
- **The engineering in the open.** Webhook intake, transactional outbox, Kafka workers, pgvector search, a cost guard, and
  failure tests (database and Kafka outages, load, soak), all in this repository.
- **Low cost per report.** About $0.001 on Claude Haiku 5.5, and similar-issue search and labels need no AI at all.

**Why not just Claude with the GitHub MCP server?** MCP lets an assistant call GitHub when a person asks in a chat. That's
enough for a maintainer triaging a few issues by hand. Triage at scale is different:

- It must run on every new issue with nobody chatting (a webhook, not a prompt).
- It must search the whole history by meaning. The MCP server uses GitHub's keyword search, and an LLM can't read 43,810
  issues per request. In the replay, keyword ranking found the original in the top 3 for 26.5% of duplicates; the vector
  index found 46.2%.
- It must be cheap and keep working when the LLM is down.
- It must not post wrong "duplicate" comments on strangers' issues.

The two fit together: TriageTag's similar-issue search could be offered as an MCP tool.

## Design decisions

- **PostgreSQL + pgvector, not Cassandra or MongoDB.** The data is relational (issues, labels, reports, deliveries) and small
  (tens of thousands of rows per repo). One database gives transactions across the issue, its embedding and the outbox, plus
  full-text search for the keyword baseline and HNSW for vectors. Cassandra suits huge write volumes with simple key access,
  which this isn't, and a separate vector store would be one more system to keep in sync.
- **Kafka between intake and work.** GitHub waits at most 10 s for a webhook answer, while embedding and LLM calls take
  seconds and can fail. Kafka separates the two, keeps per-issue order (key = issue), gives retries and a dead-letter topic,
  and lets the worker scale on its own.
- **Transactional outbox.** Writing to Postgres and to Kafka can't be one atomic step. The webhook writes the event to an
  outbox table in the same transaction, and a relay publishes it. No event is lost, and webhooks are accepted while Kafka
  is down.
- **Shadow mode first.** At a 4% duplicate rate, automatic public comments are mostly wrong even with an LLM check. So the
  default is a private report; public comments are opt-in, strict and never repeated.
- **Our own interfaces around the AI.** `EmbeddingService` and `TriageLlm` are ours, tests use a fake LLM, and prompts are
  versioned files. LLM output is parsed as strict JSON with one retry, else "unknown". Every report stores the model, prompt
  versions and tokens.
- **Measure before trusting.** Every threshold came from the replay (false alarms on non-duplicates, not just recall on
  duplicates). Ideas that didn't help were dropped, such as excluding forward-port clones from the candidates, which lowered
  recall.

## Limits

- Reports are public: anyone can open a repository's reports on triagetag.dev without a login. That's why only public
  repositories are accepted. Next: sign in with GitHub, so only a repository's maintainers see its reports
  ([docs/future-enhancements.md](docs/future-enhancements.md)).

- The duplicate and false-alarm numbers rely on what maintainers *marked*, so some "false alarms" are real duplicates nobody
  marked.
- The "already fixed?" hint reads Spring Boot versions only. Spring Boot's reference docs are one version (4.1.2), and other
  repos have no docs until configured.
- One replica of each component on one small VM: no high availability.
- MiniLM reads only about 256 word pieces per text, so long issues are judged by their start.
