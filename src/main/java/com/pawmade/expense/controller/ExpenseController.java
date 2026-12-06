package com.pawmade.expense.controller;

import com.pawmade.expense.dto.ExpenseResponse;
import com.pawmade.expense.dto.ExpenseStatsResponse;
import com.pawmade.expense.dto.GetExpensesResponse;
import com.pawmade.expense.dto.SaveExpenseRequest;
import com.pawmade.expense.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.YearMonth;

/**
 * Dépenses (livingId facultatif : sans lui, tous les livings) :
 * GET    /api/expenses?livingId=&month=2026-12              dépenses du mois
 * GET    /api/expenses/stats?livingId=&month=2026-12&months=12  chiffres des graphiques
 * POST   /api/expenses                                      ajouter (201)
 * PUT    /api/expenses/{id}                                 modifier
 * DELETE /api/expenses/{id}                                 supprimer (204)
 */
@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @GetMapping
    public ResponseEntity<GetExpensesResponse> findByMonth(
            @RequestParam(required = false) Long livingId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return ResponseEntity.ok(expenseService.findByMonth(livingId, month == null ? YearMonth.now() : month));
    }

    @GetMapping("/stats")
    public ResponseEntity<ExpenseStatsResponse> stats(
            @RequestParam(required = false) Long livingId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth month,
            @RequestParam(defaultValue = "12") int months) {
        return ResponseEntity.ok(expenseService.stats(livingId, month == null ? YearMonth.now() : month, months));
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> create(@Valid @RequestBody SaveExpenseRequest request) {
        var expense = expenseService.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(expense.id())
                .toUri();
        return ResponseEntity.created(location).body(expense);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> update(@PathVariable Long id, @Valid @RequestBody SaveExpenseRequest request) {
        return ResponseEntity.ok(expenseService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        expenseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
