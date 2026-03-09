package com.expensetracker.service;

import com.expensetracker.dto.budget.BudgetRequest;
import com.expensetracker.dto.budget.BudgetResponse;
import com.expensetracker.exception.BadRequestException;
import com.expensetracker.model.Budget;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BudgetServiceTest {
    private BudgetRepository budgetRepository;
    private CategoryRepository categoryRepository;
    private ExpenseRepository expenseRepository;
    private BudgetService budgetService;

    @BeforeEach
    void setUp() {
        budgetRepository = mock(BudgetRepository.class);
        categoryRepository = mock(CategoryRepository.class);
        expenseRepository = mock(ExpenseRepository.class);
        budgetService = new BudgetService(
                budgetRepository,
                categoryRepository,
                expenseRepository,
                mock(UserRepository.class),
                null
        );
    }

    @Test
    void rejectsForeignPrivateCategoryAndInvertedDates() {
        BudgetRequest badDates = new BudgetRequest();
        badDates.setAmount(new BigDecimal("500.00"));
        badDates.setStartDate(LocalDate.of(2026, 3, 15));
        badDates.setEndDate(LocalDate.of(2026, 3, 1));
        badDates.setPeriod(Budget.BudgetPeriod.MONTHLY);
        assertThrows(BadRequestException.class, () -> budgetService.createBudget("user-1", badDates));

        Category foreign = new Category();
        foreign.setId("cat-foreign");
        foreign.setUserId("other-user");
        foreign.setDefaultCategory(false);
        when(categoryRepository.findById("cat-foreign")).thenReturn(Optional.of(foreign));

        BudgetRequest badCat = new BudgetRequest();
        badCat.setAmount(new BigDecimal("500.00"));
        badCat.setCategoryId("cat-foreign");
        badCat.setStartDate(LocalDate.of(2026, 3, 1));
        badCat.setEndDate(LocalDate.of(2026, 3, 31));
        badCat.setPeriod(Budget.BudgetPeriod.MONTHLY);
        assertThrows(BadRequestException.class, () -> budgetService.createBudget("user-1", badCat));
    }

    @Test
    void createsBudgetForOwnedCategoryAndComputesSpentAmount() {
        Category owned = new Category();
        owned.setId("cat-1");
        owned.setUserId("user-1");
        owned.setName("Food");
        when(categoryRepository.findById("cat-1")).thenReturn(Optional.of(owned));

        Expense ex = new Expense();
        ex.setAmount(new BigDecimal("125.00"));
        when(expenseRepository.findExpensesByUserCategoryAndDateRange(
                "user-1", "cat-1", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31)))
                .thenReturn(List.of(ex));
        when(budgetRepository.save(any(Budget.class))).thenAnswer(inv -> {
            Budget b = inv.getArgument(0);
            b.setId("b-1");
            return b;
        });

        BudgetRequest req = new BudgetRequest();
        req.setCategoryId("cat-1");
        req.setAmount(new BigDecimal("500.00"));
        req.setStartDate(LocalDate.of(2026, 3, 1));
        req.setEndDate(LocalDate.of(2026, 3, 31));
        req.setPeriod(Budget.BudgetPeriod.MONTHLY);
        req.setAlertEnabled(false);

        BudgetResponse resp = budgetService.createBudget("user-1", req);
        assertEquals(new BigDecimal("125.00"), resp.getSpentAmount());
        assertEquals(new BigDecimal("375.00"), resp.getRemainingAmount());
    }
}
