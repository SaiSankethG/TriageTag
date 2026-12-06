# TriageTag on quarkusio/quarkus: 10 newest issues (6 Dec 2026)

Read-only trial: nothing was posted on GitHub. 21,801 earlier issues loaded. Each issue was compared only with older issues.
Reports: https://triagetag.dev/app.html?repo=quarkusio/quarkus

## What it found that is worth a maintainer's minute

No clear duplicate among the 10 (no match reached the 90% bar for the Claude check). Related earlier work it surfaced:

| New issue | Closest earlier issue | Checked by hand |
|---|---|---|
| [#59096](https://github.com/quarkusio/quarkus/issues/59096) reflection-free Jackson deserializer ignores the value type of a `@JsonAnySetter` map | [#55778](https://github.com/quarkusio/quarkus/issues/55778) reflection-free deserializer erases nested type arguments (closed, 87%) | Same family of bug in the same generated deserializer: values come back as `LinkedHashMap`. The #55778 fix is the place to look. |
| [#59116](https://github.com/quarkusio/quarkus/issues/59116) Gradle `imageBuild`/`imagePush` build no image when parts are cached | [#44234](https://github.com/quarkusio/quarkus/issues/44234) `imageBuild`/`imagePush` less flexible since 3.16.1 (open, 79%) | Related behaviour of the same tasks; worth cross-linking. |
| [#59090](https://github.com/quarkusio/quarkus/issues/59090) `QuarkusClassLoader.getResources` throws `NoClassDefFoundError` | [#58329](https://github.com/quarkusio/quarkus/issues/58329) `getResources("")` returns the root of every jar (closed, 80%) | Same method, different input; useful context. |

## Labels

Quarkus already labels most issues quickly (the quarkus-bot adds area labels), so this matters less here. Compared with
the labels the issues carry now: area labels right on 6 of 6 where it suggested one (`area/gradle` x3, `area/jackson`,
`area/rest`, `area/rest-client`), `kind/extension-proposal` right on #59121. `kind/bug` suggested on 9 issues.

## Missing details

Flagged on 4 of 10 (steps, logs or expected-vs-actual). Fair for #59119 (no reproducer); less useful for the detailed
contributor reports.

## What it couldn't do

- **No docs:** draft replies can cite earlier issues only; the Quarkus guides aren't loaded yet.

## Draft message (posted in GitHub Discussions, Community)

> Hi Quarkus folks,
>
> I've been building a side project called TriageTag. It looks at a new GitHub issue and points out older issues that look similar, plus anything the reporter forgot to include (version, logs, steps). It's free and open source, and it doesn't post anything on GitHub.
>
> Out of curiosity I ran it on your 10 latest issues. One thing it caught: #59096 (reflection-free Jackson deserializer ignoring the `@JsonAnySetter` value type) looks like the same family of bug as #55778, which was fixed in July, so that fix is probably the place to look. You can see what it showed here: [TriageTag report for #59096](https://triagetag.dev/app.html?repo=quarkusio/quarkus&number=59096)
>
> It also got a few things wrong, which I've written down here: [results and mistakes](https://github.com/SaiSankethG/TriageTag/blob/main/docs/outreach/quarkus.md)
>
> If it sounds useful, I'm happy to keep running it on new issues for a couple of weeks and share the notes, no setup needed on your side. If not, no worries at all. Either way, I'm open to any questions, ideas or improvements you'd like to see. Thanks for all the work on Quarkus!
>
> Sai
