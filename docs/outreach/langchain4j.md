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

## Draft message (posted in GitHub Discussions)

> **Title:** Tried a small triage tool on your recent issues
>
> Hi all! I've been building a side project called TriageTag (Java, and it actually uses LangChain4j for its Claude
> calls). It looks at a new GitHub issue and points out older issues that look similar, plus anything the reporter forgot
> to include. It's free and open source, and it doesn't post anything on GitHub.
>
> I ran it on your 10 latest issues to see if it's any use. A couple of things it found: #7423 (JsonParsingUtils) looks
> like a follow-up to #5406, which was fixed earlier, and #7411 (Ollama dropping `$defs`) is the same bug that was already
> fixed for Anthropic in #5613 and #5498. It also made a few mistakes, which I've noted here:
> https://github.com/SaiSankethG/TriageTag/blob/main/docs/outreach/langchain4j.md
>
> It's still early, so I'd really welcome ideas for improvement or any questions.
>
> If it sounds useful, I'm happy to keep running it on new issues for a couple of weeks and share the notes. If not, no
> worries. Thanks for LangChain4j!
>
> Sai
