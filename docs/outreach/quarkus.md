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
