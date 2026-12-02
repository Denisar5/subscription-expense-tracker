package com.denis.subtracker.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CategoryResponse(

        UUID id,
        UUID userId,
        String name,
        BigDecimal monthlyBudget
) {}

