package com.expensetracker.controller;

import com.expensetracker.dto.common.ApiResponse;
import com.expensetracker.dto.common.PagedResponse;
import com.expensetracker.dto.expense.ExpenseRequest;
import com.expensetracker.dto.expense.ExpenseResponse;
import com.expensetracker.exception.UnauthorizedException;
import com.expensetracker.security.UserPrincipal;
import com.expensetracker.service.ExpenseService;
import com.expensetracker.util.RateLimitUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Expenses", description = "Expense management APIs with pagination, filtering, and file upload")
public class ExpenseController {
    
    private final ExpenseService expenseService;
    private final RateLimitUtil rateLimitUtil;

    private String requireUserId(UserPrincipal userPrincipal) {
        if (userPrincipal == null || userPrincipal.getId() == null || userPrincipal.getId().isBlank()) {
            throw new UnauthorizedException("Authenticated user required");
        }
        return userPrincipal.getId();
    }

    private static int clampPage(int page) {
        return Math.max(0, page);
    }

    private static int clampSize(int size) {
        return Math.max(1, Math.min(size, 100));
    }

    @PostMapping
    @Operation(summary = "Create a new expense", description = "Add a new expense entry")
    public ResponseEntity<ApiResponse<ExpenseResponse>> createExpense(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody ExpenseRequest request) {
        String userId = requireUserId(userPrincipal);
        rateLimitUtil.checkRateLimit("expense-" + userId);
        ExpenseResponse response = expenseService.createExpense(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Expense created successfully", response));
    }
    
    @GetMapping
    @Operation(summary = "Get all expenses with pagination", 
               description = "Retrieve all expenses with pagination and sorting")
    public ResponseEntity<ApiResponse<PagedResponse<ExpenseResponse>>> getAllExpenses(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by field") @RequestParam(defaultValue = "date") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {
        PagedResponse<ExpenseResponse> response = expenseService.getAllExpenses(
                requireUserId(userPrincipal), clampPage(page), clampSize(size), sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/{expenseId}")
    @Operation(summary = "Get expense by ID", description = "Retrieve a specific expense by its ID")
    public ResponseEntity<ApiResponse<ExpenseResponse>> getExpenseById(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable String expenseId) {
        ExpenseResponse response = expenseService.getExpenseById(requireUserId(userPrincipal), expenseId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/filter/date-range")
    @Operation(summary = "Filter expenses by date range", 
               description = "Get expenses within a specific date range with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<ExpenseResponse>>> getExpensesByDateRange(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Parameter(description = "Start date (yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<ExpenseResponse> response = expenseService.getExpensesByDateRange(
                requireUserId(userPrincipal), startDate, endDate, clampPage(page), clampSize(size));
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping("/filter/category/{categoryId}")
    @Operation(summary = "Filter expenses by category", 
               description = "Get expenses for a specific category with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<ExpenseResponse>>> getExpensesByCategory(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable String categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<ExpenseResponse> response = expenseService.getExpensesByCategory(
                requireUserId(userPrincipal), categoryId, clampPage(page), clampSize(size));
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @PutMapping("/{expenseId}")
    @Operation(summary = "Update expense", description = "Update an existing expense")
    public ResponseEntity<ApiResponse<ExpenseResponse>> updateExpense(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable String expenseId,
            @Valid @RequestBody ExpenseRequest request) {
        String userId = requireUserId(userPrincipal);
        rateLimitUtil.checkRateLimit("expense-" + userId);
        ExpenseResponse response = expenseService.updateExpense(userId, expenseId, request);
        return ResponseEntity.ok(ApiResponse.success("Expense updated successfully", response));
    }
    
    @DeleteMapping("/{expenseId}")
    @Operation(summary = "Delete expense", description = "Delete an expense entry")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable String expenseId) {
        expenseService.deleteExpense(requireUserId(userPrincipal), expenseId);
        return ResponseEntity.ok(ApiResponse.success("Expense deleted successfully", null));
    }
    
    @PostMapping("/{expenseId}/receipt")
    @Operation(summary = "Upload receipt", description = "Upload receipt image/PDF for an expense")
    public ResponseEntity<ApiResponse<ExpenseResponse>> uploadReceipt(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable String expenseId,
            @Parameter(description = "Receipt file (image or PDF)") 
            @RequestParam("file") MultipartFile file) {
        String userId = requireUserId(userPrincipal);
        rateLimitUtil.checkRateLimit("upload-" + userId);
        ExpenseResponse response = expenseService.uploadReceipt(userId, expenseId, file);
        return ResponseEntity.ok(ApiResponse.success("Receipt uploaded successfully", response));
    }
}
