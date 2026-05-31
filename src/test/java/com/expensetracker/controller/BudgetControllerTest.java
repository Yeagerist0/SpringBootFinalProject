package com.expensetracker.controller;

import com.expensetracker.dto.budget.BudgetResponse;
import com.expensetracker.dto.common.ApiResponse;
import com.expensetracker.exception.UnauthorizedException;
import com.expensetracker.repository.BudgetRepository;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.security.UserPrincipal;
import com.expensetracker.service.BudgetService;
import com.expensetracker.util.RateLimitUtil;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BudgetControllerTest {

    @Test
    void rejectsNullPrincipalAndReturnsBudgetsForAuthenticatedUser() {
        BudgetRepository budgetRepo = mock(BudgetRepository.class);
        BudgetService budgetService = new BudgetService(
                budgetRepo, mock(CategoryRepository.class), mock(ExpenseRepository.class),
                mock(UserRepository.class), null);
        RateLimitUtil rateLimit = new RateLimitUtil();
        ReflectionTestUtils.setField(rateLimit, "enabled", false);

        BudgetController controller = new BudgetController(budgetService, rateLimit);
        assertThrows(UnauthorizedException.class, () -> controller.getAllBudgets(null));

        UserPrincipal user = new UserPrincipal("u1", "alice", "a@x.com", "pw", List.of(), true, true, true, true);
        when(budgetRepo.findByUserId("u1")).thenReturn(List.of());
        ResponseEntity<ApiResponse<List<BudgetResponse>>> resp = controller.getAllBudgets(user);
        assertEquals(200, resp.getStatusCode().value());
    }
}
