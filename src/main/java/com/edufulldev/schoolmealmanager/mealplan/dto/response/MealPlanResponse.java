package com.edufulldev.schoolmealmanager.mealplan.dto.response;

import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealPlanStatus;
import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record MealPlanResponse(

        UUID id,
        UUID schoolId,
        String schoolName,
        String schoolCode,
        LocalDate mealDate,
        MealType mealType,
        int studentCount,
        MealPlanStatus status,
        List<MealPlanItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
