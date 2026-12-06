package com.saisanketh.triage.web;

import com.saisanketh.triage.visits.VisitRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VisitControllerTest {

    // 23:30 in UTC on 6 Dec = already 7 Dec in India: the counter uses the UTC day.
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-06T23:30:00Z"), ZoneOffset.UTC);
    private final VisitRepository visits = mock(VisitRepository.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new VisitController(visits, clock)).build();

    @Test
    void aKnownPageIsCountedOnTheUtcDay() throws Exception {
        mvc.perform(post("/visits").param("page", "home")).andExpect(status().isNoContent());
        verify(visits).add(LocalDate.of(2026, 12, 6), "home");
    }

    @Test
    void anUnknownOrMissingPageIsRefusedAndNotCounted() throws Exception {
        mvc.perform(post("/visits").param("page", "admin")).andExpect(status().isBadRequest());
        mvc.perform(post("/visits")).andExpect(status().isBadRequest());
        verify(visits, never()).add(any(), anyString());
    }

    @Test
    void thePrivateStatsGiveTheTotalSinceWhenAndTheLast30Days() throws Exception {
        when(visits.total()).thenReturn(42L);
        when(visits.firstDay()).thenReturn(Optional.of(LocalDate.of(2026, 12, 6)));
        when(visits.perDay(LocalDate.of(2026, 11, 7))).thenReturn(List.of(new VisitRepository.Day(LocalDate.of(2026, 12, 6), 42)));
        mvc.perform(get("/stats/visits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(42))
                .andExpect(jsonPath("$.since").value("2026-12-06"))
                .andExpect(jsonPath("$.lastDays[0].day").value("2026-12-06"))
                .andExpect(jsonPath("$.lastDays[0].visits").value(42));
        mvc.perform(get("/visits"))                                             // the public read: total only
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(42))
                .andExpect(jsonPath("$.since").value("2026-12-06"))
                .andExpect(jsonPath("$.lastDays").doesNotExist());
    }
}
