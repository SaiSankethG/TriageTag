# TriageTag on apache/shardingsphere: 10 newest issues (7 Dec 2026)

Read-only trial: nothing was posted on GitHub. 12,093 earlier issues loaded. Each issue was compared only with older issues.
Reports: https://triagetag.dev/app.html?repo=apache/shardingsphere

## What it found that is worth a maintainer's minute

| New issue | What the assistant said | Checked by hand |
|---|---|---|
| [#40523](https://github.com/apache/shardingsphere/issues/40523) ResultSet getBinaryStream returns Java-serialized bytes for memory query results | [#40429](https://github.com/apache/shardingsphere/issues/40429) "ResultSet getCharacterStream returns the serialized column index..." (fixed, 92%). The Claude check said **not** a duplicate. | Correct on both counts: a different getter, but the same file (`AbstractMemoryQueryResult`) and the same `getInputStream` serialization. The #40429 fix is the natural place to start. |
| [#40579](https://github.com/apache/shardingsphere/issues/40579) LEFT JOIN predicate drops rows, and [#40580](https://github.com/apache/shardingsphere/issues/40580) predicate in one UNION branch restricts the other | Each other (77%) | Two sharding-condition bugs opened the same day; worth looking at together. |

## Labels

Weak. Most new ShardingSphere issues have no labels yet, and the assistant suggested only `in: proxy` (#40555) and
`feature: sharding` (#40579), both at low confidence. Not enough history of labelled issues to learn from.

## Missing details

Flagged "no logs" on 6 of 10. Several of these are code-level reports with a reason analysis, where logs are not needed. Noise.

## What it got wrong

- Draft replies for #40579 and #40580 pointed to old, fixed join/UNION issues (#31658, #11386) that are only loosely related.

## Draft message (for GitHub Discussions, Show and tell)

> Hi ShardingSphere folks,
>
> I've been building a side project called TriageTag. It looks at a new GitHub issue and points out older issues that look similar, suggests labels, and flags anything the reporter forgot to include. It uses a small embedding model to find similar issues and Claude (an AI model) for the checks; I reviewed every result below by hand. It's free and open source, and it doesn't post anything on GitHub.
>
> Out of curiosity I ran it on your 10 latest issues. One thing it caught: #40523 (getBinaryStream returning Java-serialized bytes for memory query results) is the sibling of #40429 (getCharacterStream, fixed in November). Same `AbstractMemoryQueryResult.getInputStream` code, so that fix is probably the place to look. It also correctly said the two are not duplicates. You can see what it showed here: [TriageTag report for #40523](https://triagetag.dev/app.html?repo=apache/shardingsphere&number=40523)
>
> It also got things wrong (weak labels, some loose links), which I've written down here: [results and mistakes](https://github.com/SaiSankethG/TriageTag/blob/main/docs/outreach/shardingsphere.md)
>
> If it sounds useful, I'm happy to keep running it on new issues for a couple of weeks and share the notes, no setup needed on your side. If not, no worries at all. Either way, I'm open to any questions, ideas or improvements you'd like to see. Thanks for all the work on ShardingSphere!
>
> Sai
