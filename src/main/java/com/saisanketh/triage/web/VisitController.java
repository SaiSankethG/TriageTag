package com.saisanketh.triage.web;

import com.saisanketh.triage.visits.VisitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

/**
 * Visitor count for the public pages. The pages' shared script (theme.js) sends {@code POST /visits?page=home} once per
 * browser, page and day. Nothing about the visitor is stored. The home page shows only the total ({@code GET /visits});
 * the per-day detail ({@code GET /stats/visits}) is not routed by the Ingress (404 from the internet, like /admin.html),
 * so it is read on the admin page through the SSH tunnel.
 * Public on purpose (no admin token, see AdminTokenFilter): anyone could add to the count with curl, which is acceptable
 * for a portfolio counter and is said so in the learning notes.
 */
@RestController
@RequiredArgsConstructor
public class VisitController {

    /** The pages that are counted; anything else is refused, so the table can't fill with junk names. */
    static final Set<String> PAGES = Set.of("home", "reports", "guide");

    /** How many days the private stats list, newest first. */
    static final int DAYS = 30;

    public record Visits(long total, LocalDate since, List<VisitRepository.Day> lastDays) {
    }

    /** What the public home page shows: just the total and since when. */
    public record Total(long total, LocalDate since) {
    }

    private final VisitRepository visits;
    private final Clock clock;

    /** Example: {@code curl -X POST 'localhost:8080/visits?page=home'} */
    @PostMapping("/visits")
    public ResponseEntity<Void> count(@RequestParam String page) {
        if (!PAGES.contains(page)) {
            return ResponseEntity.badRequest().build();
        }
        visits.add(LocalDate.now(clock.withZone(ZoneOffset.UTC)), page);
        return ResponseEntity.noContent().build();
    }

    /** Public. Example: {@code curl localhost:8080/visits} → {"total":42,"since":"2026-12-06"} */
    @GetMapping("/visits")
    public Total total() {
        return new Total(visits.total(), visits.firstDay().orElse(null));
    }

    /** Private (not routed publicly). Example: {@code curl localhost:8080/stats/visits} → {"total":42,"since":"2026-12-06","lastDays":[...]} */
    @GetMapping("/stats/visits")
    public Visits stats() {
        LocalDate today = LocalDate.now(clock.withZone(ZoneOffset.UTC));
        return new Visits(visits.total(), visits.firstDay().orElse(null), visits.perDay(today.minusDays(DAYS - 1)));
    }
}
