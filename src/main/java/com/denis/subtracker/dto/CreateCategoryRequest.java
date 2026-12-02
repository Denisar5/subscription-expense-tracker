package com.denis.subtracker.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateCategoryRequest(
        @NotNull(message = "User ID is required")
        UUID userId,
        @NotBlank(message = "Category name is required")
        @Size(max = 100)
        String name,
        @PositiveOrZero(message = "Budget must be positive")
        @Digits(integer = 12, fraction = 2)
        BigDecimal monthlyBudget
) {}

