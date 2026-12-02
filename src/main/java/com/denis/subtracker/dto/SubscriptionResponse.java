package com.denis.subtracker.dto;

import com.denis.subtracker.entity.BillingCycle;
import com.denis.subtracker.entity.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record SubscriptionResponse(

        UUID id,
        UUID userId,
        UUID categoryId,
        String name,
        BigDecimal amount,
        BillingCycle billingCycle,
        LocalDate nextBillingCycle,
        SubscriptionStatus status
) {}
