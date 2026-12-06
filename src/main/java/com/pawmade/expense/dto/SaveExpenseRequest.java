package com.pawmade.expense.dto;

import com.pawmade.expense.constant.ExpenseCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Corps du POST (création) et du PUT (remplacement) d'une dépense. */
public record SaveExpenseRequest(
        @NotNull Long livingId,
        @NotNull @Positive @Digits(integer = 6, fraction = 2) BigDecimal amount,
        @NotNull ExpenseCategory category,
        @Size(max = 100) String label,
        @NotNull @PastOrPresent LocalDate spentOn
) {
}
