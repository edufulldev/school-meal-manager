package com.edufulldev.schoolmealmanager.mealplan.dto.request;

import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record MealPlanCreateRequest(

        @NotNull(message = "School ID is required")
        UUID schoolId,

        @NotNull(message = "Meal date is required")
        LocalDate mealDate,

        @NotNull(message = "Meal type is required")
        MealType mealType
) {
}
