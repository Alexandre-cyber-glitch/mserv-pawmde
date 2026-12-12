package com.pawmade.watering.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class WateringNextDueTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 12);

    @Test
    void lastPlusFrequency() {
        assertThat(WateringService.nextDueOn(LocalDate.of(2026, 12, 10), 3, TODAY))
                .isEqualTo(LocalDate.of(2026, 12, 13));
    }

    @Test
    void overdueStaysInThePast() {
        assertThat(WateringService.nextDueOn(LocalDate.of(2026, 11, 1), 7, TODAY))
                .isEqualTo(LocalDate.of(2026, 11, 8));
    }

    @Test
    void neverWateredIsToday() {
        assertThat(WateringService.nextDueOn(null, 7, TODAY)).isEqualTo(TODAY);
    }

    @Test
    void noFrequencyMeansNoReminder() {
        assertThat(WateringService.nextDueOn(TODAY, null, TODAY)).isNull();
        assertThat(WateringService.nextDueOn(TODAY, 0, TODAY)).isNull();
    }
}
