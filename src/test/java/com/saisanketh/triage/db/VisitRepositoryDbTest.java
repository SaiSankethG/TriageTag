package com.saisanketh.triage.db;

import com.saisanketh.triage.visits.VisitRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** site_visit (V13) against a real Postgres: the upsert adds up, the total spans days and pages. */
class VisitRepositoryDbTest extends PostgresTest {

    private static final LocalDate D1 = LocalDate.of(2026, 12, 6);

    @Autowired
    private VisitRepository visits;

    @Test
    void visitsAddUpPerDayAndPageAndTheTotalCoversAll() {
        assertThat(visits.total()).isZero();
        assertThat(visits.firstDay()).isEmpty();

        visits.add(D1, "home");
        visits.add(D1, "home");
        visits.add(D1, "guide");
        visits.add(D1.plusDays(1), "reports");

        assertThat(visits.total()).isEqualTo(4);
        assertThat(visits.firstDay()).contains(D1);
        assertThat(visits.perDay(D1)).containsExactly(new VisitRepository.Day(D1.plusDays(1), 1), new VisitRepository.Day(D1, 3));
        assertThat(visits.perDay(D1.plusDays(1))).hasSize(1);
    }

    @Test
    void theDatabaseRefusesUnknownPageNames() {
        assertThatThrownBy(() -> visits.add(D1, "admin")).isInstanceOf(DataIntegrityViolationException.class);
    }
}
