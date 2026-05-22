package com.expensetracker.controller;

import com.expensetracker.dto.common.ApiResponse;
import com.expensetracker.dto.common.PagedResponse;
import com.expensetracker.dto.expense.ExpenseResponse;
import com.expensetracker.exception.UnauthorizedException;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.security.UserPrincipal;
import com.expensetracker.service.ExpenseService;
import com.expensetracker.util.FileUploadUtil;
import com.expensetracker.util.RateLimitUtil;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ExpenseControllerTest {

    @Test
    void rejectsNullPrincipalAndClampsPaginationParams() {
        ExpenseRepository expenseRepo = mock(ExpenseRepository.class);
        ExpenseService expenseService = new ExpenseService(
                expenseRepo, mock(CategoryRepository.class), new FileUploadUtil(), null);
        RateLimitUtil rateLimit = new RateLimitUtil();
        ReflectionTestUtils.setField(rateLimit, "enabled", false);

        ExpenseController controller = new ExpenseController(expenseService, rateLimit);
        assertThrows(UnauthorizedException.class, () -> controller.getAllExpenses(null, 0, 10, "date", "desc"));

        UserPrincipal user = new UserPrincipal("u1", "alice", "a@x.com", "pw", List.of(), true, true, true, true);
        when(expenseRepo.findByUserId(eq("u1"), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of()));

        ResponseEntity<ApiResponse<PagedResponse<ExpenseResponse>>> resp =
                controller.getAllExpenses(user, -5, 500, "date", "desc");
        assertEquals(200, resp.getStatusCode().value());
        verify(expenseRepo).findByUserId(eq("u1"), argThat(p -> p.getPageNumber() == 0 && p.getPageSize() == 100));
    }
}
