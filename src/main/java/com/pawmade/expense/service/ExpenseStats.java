package com.pawmade.expense.service;

import com.pawmade.expense.constant.ExpenseCategory;
import com.pawmade.expense.dto.ExpenseStatsResponse;
import com.pawmade.expense.dto.ExpenseStatsResponse.CategoryTotal;
import com.pawmade.expense.dto.ExpenseStatsResponse.MonthTotal;
import com.pawmade.expense.entity.ExpenseEntity;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;

/** Calcul des chiffres des graphiques : fonction pure, testée sans base. */
public final class ExpenseStats {

    private ExpenseStats() {
    }

    /**
     * @param expenses dépenses de la période [month - months + 1 ; month]
     * @param month    mois affiché (total + anneau par catégorie)
     * @param months   nombre de mois du graphique en barres (mois vides à 0)
     */
    public static ExpenseStatsResponse compute(List<ExpenseEntity> expenses, YearMonth month, int months) {
        // Tous les mois de la période, même vides, dans l'ordre.
        var monthly = new LinkedHashMap<YearMonth, BigDecimal>();
        for (var m = month.minusMonths(months - 1L); !m.isAfter(month); m = m.plusMonths(1)) {
            monthly.put(m, BigDecimal.ZERO);
        }
        var byCategory = new EnumMap<ExpenseCategory, BigDecimal>(ExpenseCategory.class);

        for (var e : expenses) {
            var m = YearMonth.from(e.getSpentOn());
            monthly.computeIfPresent(m, (k, total) -> total.add(e.getAmount()));
            if (m.equals(month)) byCategory.merge(e.getCategory(), e.getAmount(), BigDecimal::add);
        }

        var categories = new ArrayList<CategoryTotal>();
        byCategory.forEach((category, total) -> categories.add(new CategoryTotal(category, total)));
        categories.sort(Comparator.comparing(CategoryTotal::total).reversed()
                .thenComparing(CategoryTotal::category));

        return new ExpenseStatsResponse(
                month.toString(),
                monthly.getOrDefault(month, BigDecimal.ZERO),
                categories,
                monthly.entrySet().stream()
                        .map(entry -> new MonthTotal(entry.getKey().toString(), entry.getValue()))
                        .toList());
    }
}
