# TriageTag on spring-projects/spring-ai: 10 newest issues (6 Dec 2026)

Read-only trial: nothing was posted on GitHub. 3,027 earlier issues loaded. Each issue was compared only with older issues.
Reports: https://triagetag.dev/app.html?repo=spring-projects/spring-ai

## What it found that is worth a maintainer's minute

| New issue | What the assistant said | Checked by hand |
|---|---|---|
| [#7536](https://github.com/spring-projects/spring-ai/issues/7536) DeepSeekChatModel drops MediaPart | Closest earlier issue: [#6978](https://github.com/spring-projects/spring-ai/issues/6978) "DeepSeekChatModel silently drops UserMessage image media" (open, 74%) | **Same bug** for the first half of #7536. #7536 has no reply yet; linking it to #6978 is a 1-minute triage. The second half (custom request body) is a separate feature request. |
| [#7547](https://github.com/spring-projects/spring-ai/issues/7547) Redis `escapeTagValue()` doesn't escape `.` | [#5677](https://github.com/spring-projects/spring-ai/issues/5677) Redis TAG/Text value handling (closed, 86%) | Related earlier fix in the same converter; not the same bug. Useful context for whoever fixes it. |
| [#7557](https://github.com/spring-projects/spring-ai/issues/7557) RetrievalAugmentationAdvisor "Duplicate key" | [#5124](https://github.com/spring-projects/spring-ai/issues/5124) error in the advisor's `before` (closed, 75%) | Related area, different cause. Missing details flagged: version, steps to reproduce. |
| [#7566](https://github.com/spring-projects/spring-ai/issues/7566) Google GenAI transcription options | [#6812](https://github.com/spring-projects/spring-ai/issues/6812) Gemini transcript models (open, 75%) | Overlapping request from the same author; a fix PR is already linked. |
| [#7537](https://github.com/spring-projects/spring-ai/issues/7537) streamed text lost alongside tool-call deltas | [#7468](https://github.com/spring-projects/spring-ai/issues/7468) streamed tool-call loses reply text (open, 71%) | Likely related; worth a maintainer's look. |

## Missing details

Flagged on 6 of 10: version (#7553, #7555, #7557, #7566), logs (#7533, #7547), steps to reproduce (#7557).
Honest note: #7553 and #7566 are feature requests, where "version missing" is not very useful.

## What it got wrong or couldn't do

- **Labels:** no useful suggestions. spring-ai labels most new issues only `status: waiting-for-triage`, so there is little
  history to learn area labels from.
- **No docs:** draft replies can cite earlier issues only (3 of 10 had one); spring-ai's reference docs aren't loaded yet.
- No issue reached the 90% bar for the Claude duplicate check, so every match above is a suggestion, not a verdict.

## Draft message (posted in GitHub Discussions)

> **Title:** Tried a small triage tool on your recent issues, found a duplicate
>
> Hi Spring AI folks,
>
> I've been building a side project called TriageTag. It looks at a new GitHub issue and points out older issues that
> look similar, plus anything the reporter forgot to include (version, logs, steps). It's free and open source, and it
> doesn't post anything on GitHub.
>
> Out of curiosity I ran it on your 10 latest issues. One thing it caught: #7536 (DeepSeek dropping images) looks like the
> same bug as #6978 from September, which is still open, and #7536 hasn't had a reply yet. You can see what it showed for
> that issue here: https://triagetag.dev/app.html?repo=spring-projects/spring-ai&number=7536
>
> It also got a few things wrong, which I've written down here:
> https://github.com/SaiSankethG/TriageTag/blob/main/docs/outreach/spring-ai.md
>
> If it sounds useful, I'm happy to keep running it on new issues for a couple of weeks and share the notes, no setup
> needed on your side. If not, no worries at all. Either way, I'm open to any questions, ideas or improvements you'd like
> to see. Thanks for all the work on Spring AI!
>
> Sai
