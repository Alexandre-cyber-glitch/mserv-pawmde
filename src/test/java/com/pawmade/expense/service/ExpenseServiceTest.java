package com.pawmade.expense.service;

import com.pawmade.expense.constant.ExpenseCategory;
import com.pawmade.expense.dto.SaveExpenseRequest;
import com.pawmade.expense.entity.ExpenseEntity;
import com.pawmade.expense.exception.ExpenseNotFoundException;
import com.pawmade.expense.repository.ExpenseRepository;
import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.repository.LivingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static com.pawmade.TestLivings.dog;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    ExpenseRepository expenseRepository;
    @Mock
    LivingRepository livingRepository;
    @InjectMocks
    ExpenseService service;

    private static final LocalDate DAY = LocalDate.of(2026, 12, 4);

    private static SaveExpenseRequest request(String label) {
        return new SaveExpenseRequest(1L, new BigDecimal("42.90"), ExpenseCategory.FOOD, label, DAY);
    }

    private static ExpenseEntity expense(long id, String amount, LocalDate on) {
        var e = new ExpenseEntity();
        e.setId(id);
        e.setLiving(dog(1));
        e.setAmount(new BigDecimal(amount));
        e.setCategory(ExpenseCategory.VET);
        e.setSpentOn(on);
        return e;
    }

    @Test
    @SuppressWarnings("unchecked")
    void findByMonthMapsTheExpenses() {
        when(expenseRepository.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of(expense(2, "60", DAY)));

        var response = service.findByMonth(null, YearMonth.of(2026, 12));

        assertThat(response.expenses()).singleElement().satisfies(e -> {
            assertThat(e.livingName()).isEqualTo("Rex");
            assertThat(e.amount()).isEqualByComparingTo("60");
        });
    }

    @Test
    @SuppressWarnings("unchecked")
    void statsPeriodIsClampedBetween1And24Months() {
        when(expenseRepository.findAll(any(Specification.class))).thenReturn(List.of());

        assertThat(service.stats(1L, YearMonth.of(2026, 12), 100).monthly()).hasSize(24);
        assertThat(service.stats(1L, YearMonth.of(2026, 12), 0).monthly()).hasSize(1);
    }

    @Test
    void createTrimsTheLabel() {
        when(livingRepository.findById(1L)).thenReturn(Optional.of(dog(1)));
        when(expenseRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        var response = service.create(request("  Kibble 12 kg "));

        assertThat(response.label()).isEqualTo("Kibble 12 kg");
        assertThat(response.category()).isEqualTo(ExpenseCategory.FOOD);
        assertThat(response.spentOn()).isEqualTo(DAY);
    }

    @Test
    void blankLabelBecomesNull() {
        when(livingRepository.findById(1L)).thenReturn(Optional.of(dog(1)));
        when(expenseRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        assertThat(service.create(request("  ")).label()).isNull();
    }

    @Test
    void createForAnUnknownLivingIs404() {
        when(livingRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(request(null))).isInstanceOf(LivingNotFoundException.class);
        verify(expenseRepository, never()).save(any());
    }

    @Test
    void updateChangesTheExistingExpense() {
        var existing = expense(5, "10", DAY.minusDays(3));
        when(expenseRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(livingRepository.findById(1L)).thenReturn(Optional.of(dog(1)));

        var response = service.update(5L, request("Vet visit"));

        assertThat(response.id()).isEqualTo(5L);
        assertThat(existing.getAmount()).isEqualByComparingTo("42.90");
        assertThat(existing.getLabel()).isEqualTo("Vet visit");
    }

    @Test
    void updateOrDeleteUnknownExpenseIs404() {
        when(expenseRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(5L, request(null))).isInstanceOf(ExpenseNotFoundException.class);
        assertThatThrownBy(() -> service.delete(5L)).isInstanceOf(ExpenseNotFoundException.class);
    }

    @Test
    void deleteRemovesTheExpense() {
        var existing = expense(5, "10", DAY);
        when(expenseRepository.findById(5L)).thenReturn(Optional.of(existing));

        service.delete(5L);

        verify(expenseRepository).delete(existing);
    }
}
