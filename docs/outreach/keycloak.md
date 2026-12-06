# TriageTag on keycloak/keycloak: 10 newest issues (6 Dec 2026)

Read-only trial: nothing was posted on GitHub. 21,620 earlier issues loaded. Each issue was compared only with older issues.
Reports: https://triagetag.dev/app.html?repo=keycloak/keycloak

## What it found that is worth a maintainer's minute

| New issue | What the assistant said | Checked by hand |
|---|---|---|
| [#55815](https://github.com/keycloak/keycloak/issues/55815) Accelerate PQC rollout with an opt-in path | [#45168](https://github.com/keycloak/keycloak/issues/45168) "Review what is needed for PQC readiness" (open, 83%) | Same topic as the existing PQC planning issue. #55815 has no reply yet; linking it there is a quick triage step. |
| [#55833](https://github.com/keycloak/keycloak/issues/55833) and [#55834](https://github.com/keycloak/keycloak/issues/55834) flaky `RoleInvalidationClusterTest` | 94–96% similar to earlier flaky-test issues, but the Claude check said **not** duplicates (different test methods, different failures) | Correct: it avoided two false alarms on look-alike flaky-test reports. |
| [#55830](https://github.com/keycloak/keycloak/issues/55830) CIMD accepts a document with only `client_secret_*` methods | [#55829](https://github.com/keycloak/keycloak/issues/55829), opened the same day (80%) | Two related CIMD validation gaps from the same reporter; worth handling together. |

## Labels

Compared with the labels the issues carry now: `area/oidc` + `team/core-protocols` + `kind/bug` right on #55829, #55830;
`area/ci` + `flaky-test` + `kind/bug` right on both flaky tests; `area/admin/ui` + `kind/bug` right on #55818.
**Wrong:** #55815 got `priority/blocker` and `kind/task` (it is a feature request), and the team label is sometimes off
(`team/production-readiness` instead of `team/continuous-delivery` for the flaky tests, `team/core-clients` instead of `team/core-protocols` on #55831).

## Missing details

Flagged on the 2 flaky-test issues and 2 CIMD issues. Not useful for flaky-test reports, which follow their own template.

## What it couldn't do

- **No docs:** draft replies can cite earlier issues only; the Keycloak docs aren't loaded yet.

## Draft message (posted in GitHub Discussions, Ideas)

> Hi Keycloak folks,
>
> I've been building a side project called TriageTag. It looks at a new GitHub issue and points out older issues that look similar, suggests labels, and flags anything the reporter forgot to include. It's free and open source, and it doesn't post anything on GitHub.
>
> Out of curiosity I ran it on your 10 latest issues. One thing it caught: #55815 (speeding up the PQC rollout) covers the same ground as the open #45168 (PQC readiness), and #55815 hasn't had a reply yet. It also correctly told apart the two new RoleInvalidationClusterTest flaky-test reports from older look-alikes. You can see what it showed here: [TriageTag report for #55815](https://triagetag.dev/app.html?repo=keycloak/keycloak&number=55815)
>
> It also got a few things wrong (some labels), which I've written down here: [results and mistakes](https://github.com/SaiSankethG/TriageTag/blob/main/docs/outreach/keycloak.md)
>
> If it sounds useful, I'm happy to keep running it on new issues for a couple of weeks and share the notes, no setup needed on your side. If not, no worries at all. Either way, I'm open to any questions, ideas or improvements you'd like to see. Thanks for all the work on Keycloak!
>
> Sai
