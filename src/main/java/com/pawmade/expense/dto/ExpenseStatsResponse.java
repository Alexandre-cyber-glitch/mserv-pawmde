package com.pawmade.expense.dto;

import com.pawmade.expense.constant.ExpenseCategory;

import java.math.BigDecimal;
import java.util.List;

/**
 * Chiffres des graphiques.
 *
 * @param month      mois demandé, ex. "2026-12"
 * @param monthTotal total du mois demandé
 * @param byCategory total par catégorie pour ce mois (les plus grosses d'abord, sans les zéros)
 * @param monthly    total de chaque mois, du plus ancien au mois demandé (mois vides à 0)
 */
public record ExpenseStatsResponse(
        String month,
        BigDecimal monthTotal,
        List<CategoryTotal> byCategory,
        List<MonthTotal> monthly
) {
    public record CategoryTotal(ExpenseCategory category, BigDecimal total) {
    }

    public record MonthTotal(String month, BigDecimal total) {
    }
}
