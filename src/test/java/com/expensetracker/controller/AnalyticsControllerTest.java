package com.expensetracker.controller;

import com.expensetracker.dto.common.ApiResponse;
import com.expensetracker.exception.BadRequestException;
import com.expensetracker.exception.UnauthorizedException;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.security.UserPrincipal;
import com.expensetracker.service.AnalyticsService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AnalyticsControllerTest {

    @Test
    void validatesPrincipalAndYearBoundsOnMonthlyComparison() {
        ExpenseRepository expenseRepo = mock(ExpenseRepository.class);
        AnalyticsService analyticsService = new AnalyticsService(expenseRepo, mock(CategoryRepository.class), null);
        AnalyticsController controller = new AnalyticsController(analyticsService);

        UserPrincipal user = new UserPrincipal("u1", "alice", "a@x.com", "pw", List.of(), true, true, true, true);
        assertThrows(UnauthorizedException.class, () -> controller.getCurrentMonthAnalytics(null));
        assertThrows(BadRequestException.class, () -> controller.getMonthlyComparison(user, 1800));
        assertThrows(BadRequestException.class, () -> controller.getMonthlyComparison(user, 2200));

        when(expenseRepo.findExpensesByUserAndDateRange(eq("u1"), any(), any())).thenReturn(List.of());
        ResponseEntity<ApiResponse<Map<String, Object>>> resp = controller.getMonthlyComparison(user, 2026);
        assertEquals(200, resp.getStatusCode().value());
        assertEquals(12, resp.getBody().getData().size());
    }
}
