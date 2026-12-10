# Future enhancements

Planned work that isn't built yet. Newest first.

## 2. Jira support: triage Jira issues the same way as GitHub issues

*Recorded 10 Dec 2026. Status: planned, not started. Comes after sign-in (section 1 below).*

**Why.** Many projects, including a lot of Apache ones, track bugs in Jira instead of GitHub Issues. The duplicate problem is the same there, so the same pipeline should work.

**How it would work (outline).** A Jira source next to the GitHub one: load past issues with the Jira REST API, receive new ones through a Jira webhook, and map them into the same `issue` table with a source field. The embedding, duplicate check, labels, missing details and draft reply stay unchanged. Reports stay private to people with access, using the same idea as GitHub sign-in.

**Open questions.** Jira Cloud vs Data Center; how to authenticate (Atlassian OAuth app vs API token); how Jira components and labels map to suggested labels.

## 1. Sign in with GitHub: reports visible only to a repository's maintainers

*Recorded 5 Dec 2026. Status: planned, not started.*

**Why.** Today every report is public: once the GitHub App is installed on a repository, anyone can open its reports on
triagetag.dev without a login, including draft replies the maintainer hasn't sent. The issues themselves are public on
GitHub, so nothing secret leaks, but a maintainer may not want strangers reading unsent drafts. This is also why private
repositories are skipped today.

**How it would work.**

1. A visitor clicks **Sign in with GitHub**. GitHub asks them to authorise TriageTag (the GitHub App's own user
   authorisation), then redirects to `https://triagetag.dev/login/callback`.
2. The server exchanges the code for a short-lived user token, keeps it server-side only, and gives the browser an
   HttpOnly, Secure, SameSite session cookie.
3. For each repository, the server asks GitHub for the user's permission on it and allows access only with **triage,
   write (push) or admin**. Read access is not enough, because on a public repository everyone has read access. The answer
   is cached for about 10 minutes.
4. `GET /repos` lists only the repositories the signed-in user may see. Every report endpoint and the reports page check the
   same rule, and anyone else gets **404** (not 403, so it doesn't reveal which repositories are installed).
5. **Public demo repositories** (a config list, starting with `spring-projects/spring-boot`) stay readable without a login,
   so the live demo link keeps working.
6. Later, the same check lets **private repositories** in, because access then follows GitHub's own permissions.

**What it needs.**

- **Code:** the login flow, the permission check with its cache, filtering `/repos` and the report endpoints, and Sign in
  and Sign out buttons on the page. Tests for: no session → 404; read-only user → 404; triage user → 200; demo repository →
  200 without a login. Plus learning notes.
- **Dependency (needs sai's OK, per CLAUDE.md):** `spring-boot-starter-oauth2-client` (Spring Security). Recommended over a
  hand-written OAuth flow, because it handles the `state` (CSRF) check, session fixation and cookie flags correctly.
- **GitHub App settings (sai):** add the callback URL and generate a client secret. sai types the client ID and secret into
  the Kubernetes Secret `triage-secrets` himself.
- **Interplay:** admin calls keep using `X-Admin-Token`; the webhook keeps its own HMAC check.

**Estimate.** About 1 to 2 days of code and tests, plus about 10 minutes of GitHub App setup.
