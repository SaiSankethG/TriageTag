# TriageTag on langchain4j/langchain4j: 10 newest issues (6 Dec 2026)

Read-only trial: nothing was posted on GitHub. 2,846 earlier issues loaded. Each issue was compared only with older issues.
Reports: https://triagetag.dev/app.html?repo=langchain4j/langchain4j

## What it found that is worth a maintainer's minute

No clear duplicate among the 10 (the top match was 77%, below the 90% bar for the Claude check). It did find related
earlier work for 3 issues:

| New issue | Closest earlier issue | Checked by hand |
|---|---|---|
| [#7423](https://github.com/langchain4j/langchain4j/issues/7423) JsonParsingUtils: unmatched `}` after JSON stops extraction | [#5406](https://github.com/langchain4j/langchain4j/issues/5406) "JsonParsingUtils should ignore unmatched trailing closing delimiters" (closed, 77%) | Same function, follow-up case. The draft reply says so and asks whether the #5406 fix missed this path. #7423 has no reply yet. |
| [#7411](https://github.com/langchain4j/langchain4j/issues/7411) Ollama tool parameters drop `$defs` | [#5613](https://github.com/langchain4j/langchain4j/issues/5613) and [#5498](https://github.com/langchain4j/langchain4j/issues/5498): the same `$defs` bug, fixed for Vertex AI Anthropic and Anthropic (65%, 63%) | Same bug in another provider: the earlier fixes show how to fix it. |
| [#7403](https://github.com/langchain4j/langchain4j/issues/7403) Ollama: levels of thinking | [#4743](https://github.com/langchain4j/langchain4j/issues/4743) Ollama should send thinking back (open, 63%) | Related, not the same. |

## Missing details

Flagged on 4 of 10: version (#7403, #7411, #7420), logs (#7421).

## What it got wrong or couldn't do

- **Labels:** suggested `bug` for two `[FEATURE]` issues (#7420, #7429). Plausible on 4 (`enhancement` x3, `Agentic`).
- **No docs:** draft replies can cite earlier issues only (1 of 10 had one); the langchain4j docs aren't loaded yet.

## Draft message (sai sends it, on the langchain4j Discord or GitHub Discussions)

> Hi! I built TriageTag, an open-source triage helper (Java, it uses LangChain4j for its Claude calls). When an issue is
> opened it privately lists similar earlier issues, missing details and a draft reply; it never posts on GitHub unless a
> maintainer turns that on.
>
> I ran it read-only on your 10 newest issues. Example: #7423 (JsonParsingUtils, no reply yet) is a follow-up to the fixed
> #5406, and #7411 (Ollama drops `$defs`) is the same bug fixed for Anthropic in #5613/#5498. Full results, including its
> mistakes: https://github.com/SaiSankethG/TriageTag/blob/main/docs/outreach/langchain4j.md
>
> Would a 2-week read-only trial help whoever triages issues? Happy to hear "no", and thanks for LangChain4j.
>
> Sai Sanketh
