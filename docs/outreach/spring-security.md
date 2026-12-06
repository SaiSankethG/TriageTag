# TriageTag on spring-projects/spring-security: 10 newest issues (6 Dec 2026)

Read-only trial: nothing was posted on GitHub. 14,050 earlier issues loaded. Each issue was compared only with older issues.
Reports: https://triagetag.dev/app.html?repo=spring-projects/spring-security

## What it found that is worth a maintainer's minute

| New issue | What the assistant said | Checked by hand |
|---|---|---|
| [#20211](https://github.com/spring-projects/spring-security/issues/20211) Update reactor to 2025.0.10 | Exact duplicate of [#20209](https://github.com/spring-projects/spring-security/issues/20209) (100%, Claude: YES) | Right on the text, but both are release chores opened by a maintainer, likely one per branch. Not useful; a filter for `type: dependency-upgrade` would skip these. |
| [#20210](https://github.com/spring-projects/spring-security/issues/20210) Update reactor to 2026.0.1 | 94% similar to #20209, Claude: **not** a duplicate (different version) | Correct: the Claude check stopped a false alarm. |
| [#20232](https://github.com/spring-projects/spring-security/issues/20232) DefaultBearerTokenResolver rejects form-body tokens | [#5668](https://github.com/spring-projects/spring-security/issues/5668) extra check for `allowUriQueryParameter` (closed, 79%) | The earlier change to the same check: useful context, not a duplicate. |
| [#20215](https://github.com/spring-projects/spring-security/issues/20215) DPoP token type lost when persisted | [#20189](https://github.com/spring-projects/spring-security/issues/20189) DPoP token type not mapped (open, 70%) | Same area, possibly the same root cause. |
| [#20213](https://github.com/spring-projects/spring-security/issues/20213) SpringJWKSource ignores cached JWK set | [#8261](https://github.com/spring-projects/spring-security/issues/8261) RemoteJWKSet cache lifespan (closed, 76%) | Related, not the same. |

## Labels

- **Area label `in: oauth2`:** right on 5 of 6 (#20212, #20213, #20214, #20215, #20218). **Wrong** on #20217, which is
  about remember-me tokens. None of these issues has an area label yet, so the right ones would save a step.
- **Type label:** right on #20212, #20215, #20218. **Wrong** on #20227 (said enhancement; maintainers' label is bug).
- `type: dependency-upgrade` right on both Reactor bumps.

## Missing details

Flagged on 6 of 10. Fair for #20212 and #20214 (no version, no logs). Not useful for the two Reactor chores.

## What it couldn't do

- **No docs:** draft replies can cite earlier issues only (5 of 10 had one); the Spring Security reference docs aren't
  loaded yet.

## Draft message (posted in GitHub Discussions)

> **Title:** Tried a small triage tool on your recent issues
>
> Hi Spring Security folks,
>
> I've been building a side project called TriageTag. It looks at a new GitHub issue and points out older issues that
> look similar, suggests a label, and flags anything the reporter forgot to include. It's free and open source, and it
> doesn't post anything on GitHub.
>
> I ran it on your 10 latest issues. It picked the right area label (`in: oauth2`) for 5 of the 6 issues still waiting
> for triage, and it linked #20232 to #5668, an earlier change to the same check. It also got a couple of labels wrong,
> which I've noted here:
> https://github.com/SaiSankethG/TriageTag/blob/main/docs/outreach/spring-security.md
>
> It's still early, so I'd really welcome ideas for improvement or any questions.
>
> If it sounds useful, I'm happy to keep running it on new issues for a couple of weeks and share the notes, no setup
> needed on your side. If not, no worries. Thanks for all the work on Spring Security!
>
> Sai
