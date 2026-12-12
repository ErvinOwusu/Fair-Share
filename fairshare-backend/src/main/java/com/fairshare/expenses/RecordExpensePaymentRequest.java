package com.fairshare.expenses;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Identifies a reimbursement and its amount.
 */
public record RecordExpensePaymentRequest(
        @NotNull UUID paymentId,
        @NotNull @Positive @Digits(integer = 10,
        fraction = 2) BigDecimal amount) {}
