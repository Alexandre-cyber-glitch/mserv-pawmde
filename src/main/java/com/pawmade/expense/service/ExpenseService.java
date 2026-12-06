package com.pawmade.expense.service;

import com.pawmade.expense.dto.ExpenseResponse;
import com.pawmade.expense.dto.ExpenseStatsResponse;
import com.pawmade.expense.dto.GetExpensesResponse;
import com.pawmade.expense.dto.SaveExpenseRequest;
import com.pawmade.expense.entity.ExpenseEntity;
import com.pawmade.expense.exception.ExpenseNotFoundException;
import com.pawmade.expense.repository.ExpenseRepository;
import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.repository.LivingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;

import static com.pawmade.expense.repository.ExpenseRepository.livingIs;
import static com.pawmade.expense.repository.ExpenseRepository.spentBetween;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    /** Le graphique en barres couvre au plus 2 ans. */
    static final int MAX_MONTHS = 24;

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("spentOn"), Sort.Order.desc("id"));

    private final ExpenseRepository expenseRepository;
    private final LivingRepository livingRepository;

    /** Dépenses d'un mois (un living, ou tous si livingId est null). */
    @Transactional(readOnly = true)
    public GetExpensesResponse findByMonth(Long livingId, YearMonth month) {
        var expenses = expenseRepository.findAll(
                Specification.allOf(livingIs(livingId), spentBetween(month.atDay(1), month.plusMonths(1).atDay(1))),
                NEWEST_FIRST);
        return new GetExpensesResponse(expenses.stream().map(ExpenseResponse::from).toList());
    }

    /** Chiffres des graphiques : le mois demandé et les [months] mois jusqu'à lui. */
    @Transactional(readOnly = true)
    public ExpenseStatsResponse stats(Long livingId, YearMonth month, int months) {
        var period = Math.max(1, Math.min(months, MAX_MONTHS));
        var from = month.minusMonths(period - 1L).atDay(1);
        var to = month.plusMonths(1).atDay(1);
        var expenses = expenseRepository.findAll(Specification.allOf(livingIs(livingId), spentBetween(from, to)));
        return ExpenseStats.compute(expenses, month, period);
    }

    @Transactional
    public ExpenseResponse create(SaveExpenseRequest request) {
        var expense = new ExpenseEntity();
        apply(request, expense);
        return ExpenseResponse.from(expenseRepository.save(expense));
    }

    @Transactional
    public ExpenseResponse update(Long id, SaveExpenseRequest request) {
        var expense = expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
        apply(request, expense);
        return ExpenseResponse.from(expense);
    }

    @Transactional
    public void delete(Long id) {
        var expense = expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
        expenseRepository.delete(expense);
    }

    /** Supprime toutes les dépenses d'un living (appelé quand il est supprimé). */
    @Transactional
    public void deleteAllFor(Long livingId) {
        expenseRepository.deleteAllByLivingId(livingId);
    }

    private void apply(SaveExpenseRequest request, ExpenseEntity expense) {
        var living = livingRepository.findById(request.livingId())
                .orElseThrow(() -> new LivingNotFoundException(request.livingId()));
        expense.setLiving(living);
        expense.setAmount(request.amount());
        expense.setCategory(request.category());
        expense.setLabel(request.label() == null || request.label().isBlank() ? null : request.label().trim());
        expense.setSpentOn(request.spentOn());
    }
}
