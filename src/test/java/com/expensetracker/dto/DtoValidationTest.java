package com.expensetracker.dto;

import com.expensetracker.dto.budget.BudgetRequest;
import com.expensetracker.dto.expense.ExpenseRequest;
import com.expensetracker.model.Budget;
import com.expensetracker.model.Expense;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DtoValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validatesExpenseAndBudgetRequestConstraints() {
        ExpenseRequest badExp = new ExpenseRequest();
        badExp.setCategoryId("c1");
        badExp.setAmount(new BigDecimal("0.00"));
        badExp.setDescription("x");
        badExp.setDate(LocalDate.now().plusDays(1));
        badExp.setPaymentMethod(Expense.PaymentMethod.CASH);
        assertFalse(validator.validate(badExp).isEmpty());

        ExpenseRequest goodExp = new ExpenseRequest();
        goodExp.setCategoryId("c1");
        goodExp.setAmount(new BigDecimal("25.50"));
        goodExp.setDescription("Lunch order");
        goodExp.setDate(LocalDate.now());
        goodExp.setPaymentMethod(Expense.PaymentMethod.CREDIT_CARD);
        assertTrue(validator.validate(goodExp).isEmpty());

        BudgetRequest badBudget = new BudgetRequest();
        badBudget.setAmount(new BigDecimal("100.00"));
        badBudget.setStartDate(LocalDate.now());
        badBudget.setEndDate(LocalDate.now().plusDays(30));
        badBudget.setPeriod(Budget.BudgetPeriod.MONTHLY);
        badBudget.setAlertThreshold(150);
        assertFalse(validator.validate(badBudget).isEmpty());
    }
}
