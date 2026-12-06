package com.pawmade.expense.service;

import com.pawmade.expense.constant.ExpenseCategory;
import com.pawmade.expense.dto.ExpenseStatsResponse.CategoryTotal;
import com.pawmade.expense.dto.ExpenseStatsResponse.MonthTotal;
import com.pawmade.expense.entity.ExpenseEntity;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExpenseStatsTest {

    private static ExpenseEntity expense(String amount, ExpenseCategory category, String date) {
        var e = new ExpenseEntity();
        e.setAmount(new BigDecimal(amount));
        e.setCategory(category);
        e.setSpentOn(LocalDate.parse(date));
        return e;
    }

    private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

    @Test
    void total_du_mois_et_categories_triees_par_montant() {
        var stats = ExpenseStats.compute(List.of(
                expense("39.90", ExpenseCategory.FOOD, "2026-12-02"),
                expense("10.10", ExpenseCategory.FOOD, "2026-12-20"),
                expense("65.00", ExpenseCategory.VET, "2026-12-05"),
                expense("12.00", ExpenseCategory.TOYS, "2026-11-28")), // autre mois
                DECEMBER, 12);

        assertThat(stats.month()).isEqualTo("2026-12");
        assertThat(stats.monthTotal()).isEqualByComparingTo("115.00");
        assertThat(stats.byCategory()).containsExactly(
                new CategoryTotal(ExpenseCategory.VET, new BigDecimal("65.00")),
                new CategoryTotal(ExpenseCategory.FOOD, new BigDecimal("50.00")));
    }

    @Test
    void graphique_tous_les_mois_meme_vides_du_plus_ancien_au_plus_recent() {
        var stats = ExpenseStats.compute(List.of(
                expense("12.00", ExpenseCategory.TOYS, "2026-11-28"),
                expense("20.00", ExpenseCategory.FOOD, "2026-12-01")),
                DECEMBER, 3);

        assertThat(stats.monthly()).extracting(MonthTotal::month)
                .containsExactly("2026-10", "2026-11", "2026-12");
        assertThat(stats.monthly()).extracting(MonthTotal::total)
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(BigDecimal.ZERO, new BigDecimal("12.00"), new BigDecimal("20.00"));
    }

    @Test
    void mois_vide() {
        var stats = ExpenseStats.compute(List.of(), DECEMBER, 12);
        assertThat(stats.monthTotal()).isEqualByComparingTo("0");
        assertThat(stats.byCategory()).isEmpty();
        assertThat(stats.monthly()).hasSize(12);
        assertThat(stats.monthly().get(0).month()).isEqualTo("2026-01");
    }

    @Test
    void passage_d_annee() {
        var stats = ExpenseStats.compute(List.of(), YearMonth.of(2027, 2), 4);
        assertThat(stats.monthly()).extracting(MonthTotal::month)
                .containsExactly("2026-11", "2026-12", "2027-01", "2027-02");
    }
}
