package com.edufulldev.schoolmealmanager.food.dto.response;

import com.edufulldev.schoolmealmanager.food.domain.FoodCategory;
import com.edufulldev.schoolmealmanager.food.domain.MeasurementUnit;

import java.time.LocalDateTime;
import java.util.UUID;

public record FoodResponse(

        UUID id,
        String name,
        String code,
        FoodCategory category,
        MeasurementUnit measurementUnit,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
