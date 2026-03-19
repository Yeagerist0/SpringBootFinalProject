package com.expensetracker.service;

import com.expensetracker.dto.category.CategoryRequest;
import com.expensetracker.dto.category.CategoryResponse;
import com.expensetracker.exception.BadRequestException;
import com.expensetracker.model.Category;
import com.expensetracker.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CategoryServiceTest {
    private CategoryRepository categoryRepository;
    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryRepository = mock(CategoryRepository.class);
        categoryService = new CategoryService(categoryRepository);
    }

    @Test
    void allowsDefaultCategoryWithNullUserIdAndRejectsForeignCategory() {
        Category def = new Category();
        def.setId("cat-def");
        def.setUserId(null);
        def.setDefaultCategory(true);
        def.setName("Utilities");
        when(categoryRepository.findById("cat-def")).thenReturn(Optional.of(def));

        CategoryResponse resp = categoryService.getCategoryById("user-1", "cat-def");
        assertEquals("Utilities", resp.getName());

        Category foreign = new Category();
        foreign.setId("cat-priv");
        foreign.setUserId("user-2");
        foreign.setDefaultCategory(false);
        when(categoryRepository.findById("cat-priv")).thenReturn(Optional.of(foreign));

        assertThrows(BadRequestException.class, () -> categoryService.getCategoryById("user-1", "cat-priv"));
    }

    @Test
    void trimsNameBeforeDuplicateCheckOnCreate() {
        CategoryRequest req = new CategoryRequest();
        req.setName("  Travel  ");
        when(categoryRepository.existsByUserIdAndName("user-1", "Travel")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> categoryService.createCategory("user-1", req));

        when(categoryRepository.existsByUserIdAndName("user-1", "Travel")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals("Travel", categoryService.createCategory("user-1", req).getName());
    }
}
