package com.expensetracker.service;

import com.expensetracker.dto.expense.ExpenseRequest;
import com.expensetracker.exception.BadRequestException;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.util.FileUploadUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class ExpenseServiceTest {
    private ExpenseRepository expenseRepository;
    private CategoryRepository categoryRepository;
    private ExpenseService expenseService;

    @BeforeEach
    void setUp() {
        expenseRepository = Mockito.mock(ExpenseRepository.class);
        categoryRepository = Mockito.mock(CategoryRepository.class);
        expenseService = new ExpenseService(
                expenseRepository,
                categoryRepository,
                new FileUploadUtil(),
                null
        );
    }

    @Test
    void rejectsForeignPrivateCategoryOnCreate() {
        Category foreign = new Category();
        foreign.setId("cat-9");
        foreign.setUserId("other-user");
        foreign.setDefaultCategory(false);
        when(categoryRepository.findById("cat-9")).thenReturn(Optional.of(foreign));

        ExpenseRequest req = new ExpenseRequest();
        req.setCategoryId("cat-9");
        req.setAmount(BigDecimal.TEN);
        req.setDate(LocalDate.now());

        assertThrows(BadRequestException.class, () -> expenseService.createExpense("user-1", req));
    }

    @Test
    void rejectsInvertedDateRange() {
        assertThrows(BadRequestException.class, () ->
                expenseService.getExpensesByDateRange("user-1", LocalDate.of(2026, 3, 10), LocalDate.of(2026, 3, 1), 0, 10));
    }

    @Test
    void rejectsCrossUserReadOnGetExpenseById() {
        Expense e = new Expense();
        e.setId("exp-1");
        e.setUserId("other-user");
        when(expenseRepository.findById("exp-1")).thenReturn(Optional.of(e));

        assertThrows(BadRequestException.class, () -> expenseService.getExpenseById("user-1", "exp-1"));
    }
}
