# TriageTag on questdb/questdb: 10 newest issues (7 Dec 2026)

Read-only trial: nothing was posted on GitHub. 3,206 earlier issues loaded. Each issue was compared only with older issues.
Reports: https://triagetag.dev/app.html?repo=questdb/questdb

## What it found that is worth a maintainer's minute

| New issue | What the assistant said | Checked by hand |
|---|---|---|
| [#8730](https://github.com/questdb/questdb/issues/8730) Filters, GROUP BY and some functions keep native buffers after the cursor closes | [#5849](https://github.com/questdb/questdb/issues/5849) "cursorClosed() not called for GROUP BY cursors, causing memory leaks in json_extract()" (closed as not planned, 76%) | Same bug, reported in July 2025 (also as #5848 and #5851). Those reports were thin and closed; #8730 is the full write-up. Worth linking so the history is in one place. |
| [#8725](https://github.com/questdb/questdb/issues/8725) Period materialized view with a short REFRESH LIMIT misses part of a period | [#8298](https://github.com/questdb/questdb/issues/8298) "Period materialized view ignores DELAY for the period that ended before CREATE" (fixed, 82%) | Not the same bug, but the same refresh logic for period views. Useful pointer to the most recent fix in that code. |

## Labels

Compared with the labels the issues carry now: `Bug` + `Materialized View` right on #8725, `SQL` + `Performance` right on #8737,
`Bug` right on #8739. **Missed:** no suggestion at all on 6 of 10 (for example `Flaky Test` on #8734 and #8740, `Core` on #8752 and #8753),
and `Enhancement` was missed on #8737.

## Missing details

Flagged on 5 of 10, mostly "no logs" or "no expected vs actual". The two flaky-test reports follow their own format, so those flags are noise.

## What it couldn't do

- **No docs:** draft replies can cite earlier issues only; the QuestDB docs aren't loaded.
- Most of these issues come from contributors who already know the code, so "possible duplicate" help matters less here than for outside reports.

## Draft message (for GitHub Discussions, Show and tell)

> Hi QuestDB folks,
>
> I've been building a side project called TriageTag. It looks at a new GitHub issue and points out older issues that look similar, suggests labels, and flags anything the reporter forgot to include. It uses a small embedding model to find similar issues and Claude for the checks. It's free and open source, and it doesn't post anything on GitHub.
>
> Out of curiosity I ran it on your 10 latest issues. One thing it caught: #8730 (functions keeping native buffers after the cursor closes) is the same bug as #5849 from July 2025 (cursorClosed() not called for GROUP BY, json_extract() buffers), which was closed as not planned. #8730 is the much fuller report, so linking the two might save someone a search later. You can see what it showed here: [TriageTag report for #8730](https://triagetag.dev/app.html?repo=questdb/questdb&number=8730)
>
> It also got things wrong (it missed most labels), which I've written down here: [results and mistakes](https://github.com/SaiSankethG/TriageTag/blob/main/docs/outreach/questdb.md)
>
> If it sounds useful, I'm happy to keep running it on new issues for a couple of weeks and share the notes, no setup needed on your side. If not, no worries at all. Either way, I'm open to any questions, ideas or improvements you'd like to see. Thanks for all the work on QuestDB!
>
> Sai
