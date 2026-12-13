package com.pawmade.memory.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class MemoryRulesTest {

    @Test
    void meme_jour_les_annees_precedentes_seulement() {
        var today = LocalDate.of(2026, 12, 13);
        assertThat(MemoryRules.matches(LocalDate.of(2025, 12, 13), today)).isTrue();
        assertThat(MemoryRules.matches(LocalDate.of(2019, 12, 13), today)).isTrue();
        assertThat(MemoryRules.matches(today, today)).isFalse();
        assertThat(MemoryRules.matches(LocalDate.of(2025, 12, 14), today)).isFalse();
        assertThat(MemoryRules.matches(LocalDate.of(2025, 11, 13), today)).isFalse();
        assertThat(MemoryRules.matches(null, today)).isFalse();
    }

    @Test
    void le_29_fevrier_revient_le_28_les_annees_non_bissextiles() {
        assertThat(MemoryRules.daysOfMonth(LocalDate.of(2027, 2, 28))).containsExactly(28, 29);
        assertThat(MemoryRules.matches(LocalDate.of(2024, 2, 29), LocalDate.of(2027, 2, 28))).isTrue();
        // Année bissextile : le 29 a son propre jour.
        assertThat(MemoryRules.daysOfMonth(LocalDate.of(2028, 2, 28))).containsExactly(28);
        assertThat(MemoryRules.matches(LocalDate.of(2024, 2, 29), LocalDate.of(2028, 2, 29))).isTrue();
    }

    @Test
    void titres_et_resume() {
        assertThat(MemoryRules.title(1)).isEqualTo("1 year ago today");
        assertThat(MemoryRules.title(4)).isEqualTo("4 years ago today");
        assertThat(MemoryRules.summary(1, 0)).isEqualTo("1 photo");
        assertThat(MemoryRules.summary(3, 2)).isEqualTo("3 photos · 2 journal entries");
        assertThat(MemoryRules.summary(0, 1)).isEqualTo("1 journal entry");
    }
}
