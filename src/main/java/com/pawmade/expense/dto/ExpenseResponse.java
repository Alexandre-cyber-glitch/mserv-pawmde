package com.pawmade.expense.dto;

import com.pawmade.expense.constant.ExpenseCategory;
import com.pawmade.expense.entity.ExpenseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(
        Long id,
        Long livingId,
        String livingName,
        BigDecimal amount,
        ExpenseCategory category,
        String label,
        LocalDate spentOn
) {
    public static ExpenseResponse from(ExpenseEntity e) {
        return new ExpenseResponse(e.getId(), e.getLiving().getId(), e.getLiving().getName(),
                e.getAmount(), e.getCategory(), e.getLabel(), e.getSpentOn());
    }
}
