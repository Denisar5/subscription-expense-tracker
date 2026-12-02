package com.denis.subtracker.dto;

import com.denis.subtracker.entity.BillingCycle;
import com.denis.subtracker.entity.SubscriptionStatus;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateSubscriptionRequest(

        @NotNull(message = "User ID is required")
        UUID userId,

        UUID categoryId,
        @NotNull(message = "Name is required")
        @Size(max = 150)
        String name,
        @NotNull(message = "Amount is required")
        @Digits(integer = 12, fraction = 2)
        @PositiveOrZero(message = "Amount must be positive")
        BigDecimal amount,
        @NotNull(message = "Billing cycle is required")
        BillingCycle billingCycle,
        @NotNull(message = "Next billing date is required")
        LocalDate nextBillingDate
) {}

