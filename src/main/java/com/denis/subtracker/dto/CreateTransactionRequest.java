package com.denis.subtracker.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CreateTransactionRequest(

        @NotNull(message = "User ID is required")
        UUID userId,
        UUID subscriptionId,
        UUID categoryId,
        @NotNull(message = "Amount is required")
        @PositiveOrZero(message = "Amount must be positive")
        @Digits(integer = 12, fraction = 2)
        BigDecimal amount,
        Instant billedAt
) {}

