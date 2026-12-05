package com.pawmade.alert.service;

import com.pawmade.alert.constant.AlertStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class AlertRulesTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 5);

    @Test
    void statut_selon_les_jours_restants() {
        assertThat(AlertRules.status(TODAY.minusDays(1), TODAY)).isEqualTo(AlertStatus.OVERDUE);
        assertThat(AlertRules.status(TODAY, TODAY)).isEqualTo(AlertStatus.TODAY);
        assertThat(AlertRules.status(TODAY.plusDays(7), TODAY)).isEqualTo(AlertStatus.SOON);
        assertThat(AlertRules.status(TODAY.plusDays(8), TODAY)).isEqualTo(AlertStatus.LATER);
    }

    @Test
    void prochain_anniversaire() {
        assertThat(AlertRules.nextBirthday(LocalDate.of(2020, 12, 10), TODAY))
                .isEqualTo(LocalDate.of(2026, 12, 10));
        assertThat(AlertRules.nextBirthday(LocalDate.of(2020, 12, 5), TODAY))
                .isEqualTo(TODAY); // c'est aujourd'hui
        assertThat(AlertRules.nextBirthday(LocalDate.of(2020, 1, 2), TODAY))
                .isEqualTo(LocalDate.of(2027, 1, 2)); // passé cette année
    }

    @Test
    void ne_un_29_fevrier_fete_le_1er_mars_les_annees_non_bissextiles() {
        var leap = LocalDate.of(2024, 2, 29);
        assertThat(AlertRules.nextBirthday(leap, LocalDate.of(2027, 1, 1)))
                .isEqualTo(LocalDate.of(2027, 3, 1));
        assertThat(AlertRules.nextBirthday(leap, LocalDate.of(2028, 1, 1)))
                .isEqualTo(LocalDate.of(2028, 2, 29));
    }

    @Test
    void pas_d_anniversaire_pour_une_naissance_aujourd_hui_ou_future() {
        assertThat(AlertRules.nextBirthday(TODAY, TODAY)).isNull();
        assertThat(AlertRules.nextBirthday(TODAY.plusDays(3), TODAY)).isNull();
        assertThat(AlertRules.nextBirthday(null, TODAY)).isNull();
    }

    @Test
    void age_fete() {
        assertThat(AlertRules.ageAt(LocalDate.of(2023, 6, 15), LocalDate.of(2026, 6, 15))).isEqualTo(3);
    }
}
