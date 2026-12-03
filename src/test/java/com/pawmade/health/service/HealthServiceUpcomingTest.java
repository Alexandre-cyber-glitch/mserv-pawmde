package com.pawmade.health.service;

import com.pawmade.health.constant.HealthCareType;
import com.pawmade.health.entity.HealthEventEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Règle des rappels : pour chaque soin (type + nom), seul le plus récent
 * compte. Test unitaire pur : pas de Spring, pas de base de données.
 */
class HealthServiceUpcomingTest {

    private static long ids = 1;

    private static HealthEventEntity event(HealthCareType type, String label, String doneOn, String nextDueOn) {
        var e = new HealthEventEntity(null);
        e.setId(ids++);
        e.setType(type);
        e.setLabel(label);
        e.setDoneOn(LocalDate.parse(doneOn));
        e.setNextDueOn(nextDueOn == null ? null : LocalDate.parse(nextDueOn));
        return e;
    }

    @Test
    void refaire_un_soin_remplace_le_rappel_precedent() {
        // Historique du plus récent au plus ancien (comme le repository).
        var recent = event(HealthCareType.DEWORMING, null, "2026-12-01", "2027-03-01");
        var old = event(HealthCareType.DEWORMING, null, "2026-09-01", "2026-12-01");

        var upcoming = HealthService.upcoming(List.of(recent, old));

        assertThat(upcoming).singleElement()
                .satisfies(u -> {
                    assertThat(u.eventId()).isEqualTo(recent.getId());
                    assertThat(u.dueOn()).isEqualTo(LocalDate.parse("2027-03-01"));
                });
    }

    @Test
    void deux_vaccins_differents_ont_chacun_leur_rappel_tries_par_date() {
        var rabies = event(HealthCareType.VACCINE, "Rage", "2026-06-01", "2027-06-01");
        var dhpp = event(HealthCareType.VACCINE, "CHPPiL", "2026-01-15", "2027-01-15");

        var upcoming = HealthService.upcoming(List.of(rabies, dhpp));

        assertThat(upcoming).extracting(u -> u.label()).containsExactly("CHPPiL", "Rage");
    }

    @Test
    void meme_nom_avec_casse_ou_espaces_differents_est_le_meme_soin() {
        var recent = event(HealthCareType.VACCINE, " rage ", "2026-06-01", "2027-06-01");
        var old = event(HealthCareType.VACCINE, "Rage", "2025-06-01", "2026-06-01");

        assertThat(HealthService.upcoming(List.of(recent, old))).hasSize(1);
    }

    @Test
    void le_dernier_soin_sans_rappel_annule_le_rappel() {
        var recent = event(HealthCareType.FLEA_TICK, null, "2026-12-01", null);
        var old = event(HealthCareType.FLEA_TICK, null, "2026-11-01", "2026-12-01");

        assertThat(HealthService.upcoming(List.of(recent, old))).isEmpty();
    }
}
