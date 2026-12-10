package com.saisanketh.triage.web;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/** The pages are static files (Spring Boot serves classpath:/static/ at /): landing at /, reports at /app.html. Checks they are there and safe. */
class DemoPageTest {

    @Test
    void pagesAreNotCachedByTheJarsFixed1980Date() throws Exception {
        String yml = new ClassPathResource("application.yml").getContentAsString(StandardCharsets.UTF_8);

        // Every file in the jar has the same 1980 date, so Last-Modified would answer 304 forever and hide new deploys.
        assertThat(yml).contains("no-cache: true", "use-last-modified: false");
    }

    @Test
    void everyPageHasTheThreeBarFavicon() throws Exception {
        String icon = new ClassPathResource("static/favicon.svg").getContentAsString(StandardCharsets.UTF_8);
        assertThat(icon).contains("#e5584a", "#e6a832", "#4fae78");   // the red, amber and green bars of the header logo
        for (String page : new String[]{"index.html", "app.html", "guide.html", "admin.html"}) {
            assertThat(new ClassPathResource("static/" + page).getContentAsString(StandardCharsets.UTF_8))
                    .as(page).contains("<link rel=\"icon\" href=\"/favicon.svg\" type=\"image/svg+xml\">");
        }
    }

    @Test
    void theLandingPageShowsOnlyTheFeaturedRepositories() throws Exception {
        String html = new ClassPathResource("static/index.html").getContentAsString(StandardCharsets.UTF_8);

        assertThat(html).contains("const FEATURED = [", "triaged.slice(0, 6)", "See all repositories in the reports page");
    }

    @Test
    void theReportsPageCallsTheReportApiAndNeverInsertsHtml() throws Exception {
        String html = new ClassPathResource("static/app.html").getContentAsString(StandardCharsets.UTF_8);

        assertThat(html).contains("fetch(`/reports/${repo}/${number}`");
        assertThat(html).doesNotContain("innerHTML");          // text from issues and the LLM goes in as text only
        assertThat(html).doesNotContain("<script src=\"http");       // no external scripts, no new dependency
        assertThat(html).contains("fetch('/settings')", "fetch('/repos')", "/repos/${repo}/issues?", "URLSearchParams(location.search)");
        assertThat(html).contains("@media (max-width: 820px)", ":focus-visible");   // dark mode lives in theme.css
        // Maintainer-first: four words instead of percentages, a one-line why, filters, and copy buttons (nothing is posted).
        assertThat(html).contains("'Likely duplicate'", "'Possible duplicate'", "'Needs info'", "'Looks new'", "function whyOf(",
                "id=\"filters\"", "id=\"open-only\"", "Copy reply", "Duplicate of #", "Open on GitHub", "This issue and its best match");
        assertThat(html).contains("body.reading main { order: -1; }");   // phones: the report first
        // Priority order with a marker on the top issue; filters wrap so all five show (Round 21); titles, reason on select/hover.
        assertThat(html).contains("const PRIORITY = { likely: 0, possible: 1, info: 2, new: 3 };", "'Look at this first'",
                ".filters { display: flex; flex-wrap: wrap;", "title: `#${number} ${title}`", ".list button[aria-current=\"true\"] .y { display: block; }");
        // UI loop fixes: phones never scroll sideways; the duplicate comment marks, it doesn't close; only the draft is a card.
        assertThat(html).contains("grid-template-columns: minmax(0, 1fr)", "min-width: 0;", "marks the issue as a duplicate on GitHub", "querySelector('[aria-pressed=\"true\"]').focus()",
                "class: 'plain' }, el('h2', {}, 'This issue and its best match')").doesNotContain("lets GitHub close");
        // Round 21: code blocks in an issue's text are rendered with textContent only, never as HTML.
        assertThat(html).contains("function issueText(text)", "el('pre', { class: 'code' }, body)").doesNotContain("innerHTML");
        assertThat(html).contains("id=\"repo-count\"", "example report${r.triaged === 1 ? '' : 's'} · ${r.issues.toLocaleString()} issues searched");   // counts under the picker, not cut off inside it
        // The public page only reads: no admin token box, no POST.
        assertThat(html).doesNotContain("X-Admin-Token").doesNotContain("admin-token").doesNotContain("method: 'POST'")
                .doesNotContain("localStorage");
    }

    @Test
    void theAdminPageSendsTheTokenOnlyAsAHeaderAndIsNotRoutedPublicly() throws Exception {
        String admin = new ClassPathResource("static/admin.html").getContentAsString(StandardCharsets.UTF_8);

        // The admin token is sent only as a header, kept only in sessionStorage, never put in the URL or localStorage.
        assertThat(admin).contains("'X-Admin-Token': adminToken()", "sessionStorage.setItem('triage-admin-token'", "noindex");
        assertThat(admin).contains("fetch('/stats/visits')");   // private visitor counts
        assertThat(admin).contains("<select id=\"repo\"", "fetch('/repos')");   // repository picked from the same list as the reports page
        assertThat(admin).doesNotContain("localStorage").doesNotContain("innerHTML").doesNotContain("<script src=\"http");
        assertThat(admin).doesNotContainPattern("URLSearchParams\\([^)]*[Tt]oken");
    }

    @Test
    void theGuidePageIsThereAndLinkedFromTheReportsPage() throws Exception {
        String guide = new ClassPathResource("static/guide.html").getContentAsString(StandardCharsets.UTF_8);
        String page = new ClassPathResource("static/app.html").getContentAsString(StandardCharsets.UTF_8);

        assertThat(page).contains("href=\"/guide.html\"", "href=\"/\"", "fetch(`/reports/${repo}?limit=50`)");
        assertThat(guide).contains("How to read a report", "What is posted on GitHub", "Install it on your repository", "Use it on a new issue",
                "https://github.com/apps/triagetag-sai/installations/new").doesNotContain("free trial phase").doesNotContain("<script>");   // no inline script; only the shared theme.js
    }

    @Test
    void theLandingPageShowsALiveSampleAndSendsCheckIssuesToTheReportsPage() throws Exception {
        String landing = new ClassPathResource("static/index.html").getContentAsString(StandardCharsets.UTF_8);

        assertThat(landing).contains("href=\"/app.html\">Check issues</a>", "fetch('/repos')", "fetch(`/reports/${repo}?limit=50`)",
                "Who it's for", "Individual developers", "Engineering teams", "How to use it");
        assertThat(landing).contains("prefers-reduced-motion");
        assertThat(landing).contains("id=\"visits\" hidden", "fetch('/visits')",      // the total as a fifth tile, hidden until it loads
                "const VISITS_SHOWN_FROM = 100;", "v.total < VISITS_SHOWN_FROM) return;",
                "grid-template-columns: repeat(4, minmax(0, 1fr))", "classList.add('five')", ".stat-tile[hidden] { display: none; }")  // and until there are 100 real visits
                .doesNotContain("/stats/visits");                                         // the per-day detail is admin-only
        // "How it helps": one tag colour per box (duplicates red, missing details blue, draft amber, already fixed green); bands alternate.
        assertThat(landing).containsSubsequence("benefit red", "benefit blue", "benefit amber", "benefit green")
                .contains("<section class=\"block band wash-");
        assertThat(landing).contains(".steps > li { min-height: 50vh; }", "class=\"hero-glow\"", "with-grid", "wash-red", "wash-green");
        assertThat(landing).contains("id=\"rail\"", "addEventListener('scroll', request, { passive: true })", "function nudgeTag(");
        assertThat(landing).contains("https://github.com/apps/triagetag-sai/installations/new", "overflow-x: auto; position: relative;")
                .doesNotContain("Coming soon", "coming soon");  // the App is public: real Install links; no phone sideways scroll   // the step animation does not autoplay for users who turned motion off
        assertThat(landing).doesNotContain("innerHTML").doesNotContain("<script src=\"http").doesNotContain("localStorage")
                .doesNotContain("X-Admin-Token");                 // the landing page only reads
    }

    @Test
    void everyPageSharesOneThemeAndOneHeaderBoxAndMotionStopsForReducedMotion() throws Exception {
        for (String page : new String[]{"index.html", "app.html", "guide.html", "admin.html"}) {
            String html = new ClassPathResource("static/" + page).getContentAsString(StandardCharsets.UTF_8);
            assertThat(html).as(page).contains("<link rel=\"stylesheet\" href=\"/theme.css\">").doesNotContain(":root {");
        }
        for (String page : new String[]{"index.html", "app.html", "guide.html"}) {   // same header box: nothing jumps
            assertThat(new ClassPathResource("static/" + page).getContentAsString(StandardCharsets.UTF_8)).as(page)
                    .contains(".bar-inner { max-width: none; margin: 0; padding: 12px 24px;");
        }
        for (String page : new String[]{"index.html", "app.html", "guide.html", "admin.html"}) {   // the only script file is our own theme.js
            String html = new ClassPathResource("static/" + page).getContentAsString(StandardCharsets.UTF_8);
            assertThat(html).as(page).contains("<script src=\"/theme.js\"></script>");
            if (!page.equals("admin.html")) assertThat(html).as(page).contains("class=\"theme-toggle\"");
        }
        String themeJs = new ClassPathResource("static/theme.js").getContentAsString(StandardCharsets.UTF_8);
        assertThat(themeJs).contains("data-theme", "localStorage", "fetch('/visits?page=' + page, { method: 'POST'")
                .doesNotContainIgnoringCase("token");   // stores only the light/dark choice and the day of the last counted visit
        String theme = new ClassPathResource("static/theme.css").getContentAsString(StandardCharsets.UTF_8);
        assertThat(theme).contains("@media (prefers-reduced-motion: reduce)", "animation: none !important",
                ":root[data-theme=\"dark\"]", ":root:not([data-theme=\"light\"])", ".bar .bar-inner { max-width: 1200px; margin: 0 auto;", "@keyframes swing", "@keyframes fill", "prefers-color-scheme: dark", ".hero-glow::before", "body::after", "feTurbulence", "@keyframes drift", "--body: \"Geist\"", ".num { font-family: var(--body)", "--mono: \"Geist Mono\"");
    }
}
