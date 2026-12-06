package com.saisanketh.triage.visits;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Optional;

/** The site_visit table (Flyway V13), plain SQL: one counter per UTC day and page. */
@Repository
@RequiredArgsConstructor
public class VisitRepository {

    private final JdbcTemplate jdbc;

    /** Adds one visit. "Insert, or add 1 if the row exists" in one statement, so two visits at once can't lose a count. */
    public void add(LocalDate day, String page) {
        jdbc.update("""
                INSERT INTO site_visit (day, page, visits) VALUES (?, ?, 1)
                ON CONFLICT (day, page) DO UPDATE SET visits = site_visit.visits + 1
                """, Date.valueOf(day), page);
    }

    /** All visits ever, on all pages. */
    public long total() {
        Long sum = jdbc.queryForObject("SELECT COALESCE(SUM(visits), 0) FROM site_visit", Long.class);
        return sum == null ? 0 : sum;
    }

    /** The first day anything was counted, if any. */
    public Optional<LocalDate> firstDay() {
        Date first = jdbc.queryForObject("SELECT MIN(day) FROM site_visit", Date.class);
        return Optional.ofNullable(first).map(Date::toLocalDate);
    }
}
