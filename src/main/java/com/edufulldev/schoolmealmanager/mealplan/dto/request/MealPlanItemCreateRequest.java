package com.edufulldev.schoolmealmanager.mealplan.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record MealPlanItemCreateRequest(

        @NotNull(message = "Food ID is required")
        UUID foodId,

        @NotNull(message = "Quantity per student is required")
        @Positive(message = "Quantity must be greater than zero")
        @Digits(integer = 6, fraction = 6)
        BigDecimal quantityPerStudent
) {
}
