package com.expensetracker.service;

import com.expensetracker.dto.analytics.AnalyticsResponse;
import com.expensetracker.exception.BadRequestException;
import com.expensetracker.model.Expense;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AnalyticsServiceTest {
    private ExpenseRepository expenseRepository;
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        expenseRepository = mock(ExpenseRepository.class);
        analyticsService = new AnalyticsService(
                expenseRepository,
                mock(CategoryRepository.class),
                null
        );
    }

    @Test
    void rejectsNullOrInvertedDateRanges() {
        assertThrows(BadRequestException.class, () ->
                analyticsService.getAnalytics("u1", null, LocalDate.of(2026, 3, 31)));
        assertThrows(BadRequestException.class, () ->
                analyticsService.getAnalytics("u1", LocalDate.of(2026, 3, 20), LocalDate.of(2026, 3, 1)));
    }

    @Test
    void handlesNullCategoryAndPaymentMethodDuringAggregation() {
        Expense e = new Expense();
        e.setId("e1");
        e.setAmount(new BigDecimal("42.50"));
        e.setDescription("Coffee");
        e.setDate(LocalDate.of(2026, 3, 10));
        when(expenseRepository.findExpensesByUserAndDateRange(
                "u1", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31)))
                .thenReturn(List.of(e));

        AnalyticsResponse resp = analyticsService.getAnalytics(
                "u1", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
        assertEquals(new BigDecimal("42.50"), resp.getSummary().getTotalExpenses());
        assertEquals(new BigDecimal("42.50"), resp.getPaymentMethodBreakdown().get("UNKNOWN"));
    }
}
