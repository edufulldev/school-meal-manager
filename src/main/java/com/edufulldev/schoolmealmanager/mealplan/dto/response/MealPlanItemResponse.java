package com.edufulldev.schoolmealmanager.mealplan.dto.response;

import com.edufulldev.schoolmealmanager.food.domain.MeasurementUnit;

import java.math.BigDecimal;
import java.util.UUID;

public record MealPlanItemResponse(

        UUID id,
        UUID foodId,
        String foodName,
        String foodCode,
        MeasurementUnit measurementUnit,
        BigDecimal quantityPerStudent,
        BigDecimal totalQuantity
) {
}
