package com.expensetracker.controller;

import com.expensetracker.dto.category.CategoryResponse;
import com.expensetracker.dto.common.ApiResponse;
import com.expensetracker.exception.UnauthorizedException;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.security.UserPrincipal;
import com.expensetracker.service.CategoryService;
import com.expensetracker.util.RateLimitUtil;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CategoryControllerTest {

    @Test
    void rejectsNullPrincipalAndListsUserCategories() {
        CategoryRepository categoryRepo = mock(CategoryRepository.class);
        CategoryService categoryService = new CategoryService(categoryRepo);
        RateLimitUtil rateLimit = new RateLimitUtil();
        ReflectionTestUtils.setField(rateLimit, "enabled", false);

        CategoryController controller = new CategoryController(categoryService, rateLimit);
        assertThrows(UnauthorizedException.class, () -> controller.getAllCategories(null));

        UserPrincipal user = new UserPrincipal("u1", "alice", "a@x.com", "pw", List.of(), true, true, true, true);
        when(categoryRepo.findByUserIdOrDefaultCategoryTrue("u1")).thenReturn(List.of());
        ResponseEntity<ApiResponse<List<CategoryResponse>>> resp = controller.getAllCategories(user);
        assertEquals(200, resp.getStatusCode().value());
    }
}
