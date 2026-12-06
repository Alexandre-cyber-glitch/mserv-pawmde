package com.pawmade.expense.dto;

import java.util.List;

/** Dépenses d'un mois, de la plus récente à la plus ancienne. */
public record GetExpensesResponse(
        List<ExpenseResponse> expenses
) {
}
