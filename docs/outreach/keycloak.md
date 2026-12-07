# TriageTag on keycloak/keycloak: 10 newest issues (6 Dec 2026)

Read-only trial: nothing was posted on GitHub. 21,620 earlier issues loaded. Each issue was compared only with older issues.
Reports: https://triagetag.dev/app.html?repo=keycloak/keycloak

## What it found that is worth a maintainer's minute

| New issue | What the assistant said | Checked by hand |
|---|---|---|
| [#55815](https://github.com/keycloak/keycloak/issues/55815) Accelerate PQC rollout with an opt-in path | [#45168](https://github.com/keycloak/keycloak/issues/45168) "Review what is needed for PQC readiness" (open, 83%) | Same topic as the existing PQC planning issue. #55815 has no reply yet; linking it there is a quick triage step. |
| [#55833](https://github.com/keycloak/keycloak/issues/55833) and [#55834](https://github.com/keycloak/keycloak/issues/55834) flaky `RoleInvalidationClusterTest` | 94–96% similar to earlier flaky-test issues, but the Claude check said **not** duplicates (different test methods, different failures) | Correct: it avoided two false alarms on look-alike flaky-test reports. |
| [#55830](https://github.com/keycloak/keycloak/issues/55830) CIMD accepts a document with only `client_secret_*` methods | [#55829](https://github.com/keycloak/keycloak/issues/55829), opened the same day (80%) | Two related CIMD validation gaps from the same reporter; worth handling together. |

## Labels

Compared with the labels the issues carry now: `area/oidc` + `team/core-protocols` + `kind/bug` right on #55829, #55830;
`area/ci` + `flaky-test` + `kind/bug` right on both flaky tests; `area/admin/ui` + `kind/bug` right on #55818.
**Wrong:** #55815 got `priority/blocker` and `kind/task` (it is a feature request), and the team label is sometimes off
(`team/production-readiness` instead of `team/continuous-delivery` for the flaky tests, `team/core-clients` instead of `team/core-protocols` on #55831).

## Missing details

Flagged on the 2 flaky-test issues and 2 CIMD issues. Not useful for flaky-test reports, which follow their own template.

## What it couldn't do

- **No docs:** draft replies can cite earlier issues only; the Keycloak docs aren't loaded yet.
