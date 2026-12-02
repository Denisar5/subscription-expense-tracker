package com.denis.subtracker.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID userId,
        UUID subscriptionId,
        UUID categoryId,
        BigDecimal amount,
        Instant billedAt
) {}

