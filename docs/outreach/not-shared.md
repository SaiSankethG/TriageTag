# Projects tried but not shared (7 Dec 2026)

Same run as the others: 10 newest issues each, all earlier issues loaded. The results were too weak to be worth a
maintainer's time, so nothing was posted. Written down because the mistakes are useful.

| Project | Issues loaded | Why not shared |
|---|---|---|
| apache/pulsar | 7,685 | No new link a maintainer didn't already have: the best match (#27828 and the open #27801) is already connected by the reporter through PR #27817. Draft replies often named an unrelated issue first (for example #27602, about client POMs, for a managed-ledger bug) and then said it was different. |
| trinodb/trino | 8,377 | No real duplicate. Two drafts were misleading: #32541 (flaky `TestCassandraTls`) was pointed at a different flaky test's fix (#19926), and #32578 (double to varchar precision) at #15323 (a `.0` formatting question). No labels suggested; Trino labels few issues. |
| openrewrite/rewrite | 2,934 | The only close pair (#10282 and #10329) is the same reporter on the same recipe. The #10329 draft claimed #4333 covered the same `dependencyManagement` problem; it doesn't (#4333 is about `versionPattern`). Labels: `bug` right on 3 issues, `enhancement` right on #10244. |
| apache/hudi | 7,893 | 10 of 10 newest issues were opened by project members; half are planned Trino-connector work items. Nothing for duplicate search to catch. Label `component:trino` right on 3. |
| helidon-io/helidon | 5,494 | Helidon opens one issue per release branch for the same fix (for example #13241 for 28.x, #12415 for 27.x, and the second one links the first). The Claude check called two of these pairs duplicates (#13241, #13246) and a third pair not (#13237): wrong twice, and inconsistent. |
| apache/seatunnel | 5,398 | #13884 (Meilisearch connector) repeats #8207, but #8207 was closed by the stale bot, and the draft wrongly said it was "fixed". Maintainers had already answered #13884, so the link adds little. |

## What this taught me (product fixes to make)

1. **Don't draft a reply that says "this is a different problem".** When the best match is only loosely related, the draft
   should say there is no good match instead of naming one and explaining why it doesn't fit.
2. **Missing-details checks should skip flaky-test and code-level reports** that already include a reason analysis.
3. **Read "closed as completed" with care.** Many projects close old issues with a stale bot. TriageTag should check for that before saying an issue was fixed.
4. **One issue per release branch is normal in some projects** (Helidon). Same title + different branch label should not count as a duplicate.
5. **Projects whose issues mostly come from core contributors** gain little from duplicate search. Outside reports are where it helps.
