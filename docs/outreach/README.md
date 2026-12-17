# Outreach trial results

On 6 and 7 Dec 2026 TriageTag was run, read-only, on the 10 newest issues of 13 Java projects. TriageTag itself posted
nothing on their GitHub; I shared these results in one discussion per project (see "Sent" below). Each file shows what
the assistant found, checked by hand, including what it got wrong.

| Project | Earlier issues loaded (issues only, no PRs) | Strongest finding | File |
|---|---|---|---|
| langchain4j/langchain4j | 2,846 | Related earlier fixes for 3 of 10 issues; no clear duplicate | [langchain4j.md](langchain4j.md) |
| spring-projects/spring-ai | 3,027 | #7536 repeats the open #6978 (DeepSeek drops images); #7536 has no reply yet | [spring-ai.md](spring-ai.md) |
| spring-projects/spring-security | 14,050 | Area label `in: oauth2` right on 5 of 6; Claude check correctly rejected a 94% false alarm | [spring-security.md](spring-security.md) |
| quarkusio/quarkus | 21,801 | #59096 is the same family of bug as the fixed #55778 (reflection-free Jackson) | [quarkus.md](quarkus.md) |
| keycloak/keycloak | 21,620 | #55815 (no reply yet) belongs with the open PQC issue #45168; flaky-test look-alikes correctly not called duplicates | [keycloak.md](keycloak.md) |
| questdb/questdb | 3,206 | #8730 is the same bug as #5849 (July 2025, closed as not planned); #8730 is the fuller report | [questdb.md](questdb.md) |
| apache/shardingsphere | 12,093 | #40523 is the sibling of the fixed #40429 (same `getInputStream` code); Claude check correctly said not a duplicate | [shardingsphere.md](shardingsphere.md) |
| pulsar, trino, openrewrite, hudi, helidon, seatunnel | 37,781 | Too weak to share; mistakes written down | [not-shared.md](not-shared.md) |

**How it was run.** All of each project's past issues were loaded and embedded (all-MiniLM-L6-v2). Each new issue was then
compared only with issues opened before it. The Claude duplicate check runs only when the top match is 90% similar or more.
Reference docs are set up only for spring-boot, so draft replies here can cite earlier issues but not the project's docs.
AI cost: 97,629 tokens on Claude Haiku 5.5 for the first 50 issues (about $0.10), 132,598 tokens for the next 50, and 51,278 for the last 30.

## Sent

| Date | Project | Where | Link | Reply |
|---|---|---|---|---|
| 6 Dec 2026 | spring-projects/spring-ai | Discussions, Show and tell | [#7568](https://github.com/spring-projects/spring-ai/discussions/7568) | waiting |
| 6 Dec 2026 | langchain4j/langchain4j | Discussions, Show and tell | [#7439](https://github.com/langchain4j/langchain4j/discussions/7439) | waiting |
| 6 Dec 2026 | keycloak/keycloak | Discussions, Ideas | [#55838](https://github.com/keycloak/keycloak/discussions/55838) | waiting |
| 7 Dec 2026 | quarkusio/quarkus | Discussions, Community | [#59126](https://github.com/quarkusio/quarkus/discussions/59126) | waiting |
| 7 Dec 2026 | questdb/questdb | Discussions, Show and tell | [#8767](https://github.com/questdb/questdb/discussions/8767) | waiting; follow-up posted 17 Dec (#8730 fixed in #8741) |
| 7 Dec 2026 | apache/shardingsphere | Discussions, Show and tell | [#40597](https://github.com/apache/shardingsphere/discussions/40597) | waiting |

**Write-up:** 10 Dec 2026, dev.to (original): [I built an AI tool that spots duplicate GitHub issues: results from Spring, Keycloak and QuestDB](https://dev.to/g01san/i-built-triagetag-an-ai-assistant-that-takes-the-busywork-out-of-github-issue-triage-5ff4)
Copy: 13 Dec 2026, Hashnode, canonical URL set to the dev.to post: [saisankethg.hashnode.dev](https://saisankethg.hashnode.dev/i-built-triagetag-an-ai-assistant-that-takes-the-busywork-out-of-github-issue-triage)
Copy: Medium, canonical URL set to the dev.to post: [medium.com/@g01sanketh](https://medium.com/@g01sanketh/i-built-an-ai-tool-that-spots-duplicate-github-issues-results-from-spring-keycloak-and-questdb-b6c2e9176af1)
