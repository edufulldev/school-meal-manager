package com.edufulldev.schoolmealmanager.food.dto.request;

import com.edufulldev.schoolmealmanager.food.domain.FoodCategory;
import com.edufulldev.schoolmealmanager.food.domain.MeasurementUnit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FoodCreateRequest(

        @NotBlank(message = "Food name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "Food code is required")
        @Size(max = 30)
        String code,

        @NotNull(message = "Food category is required")
        FoodCategory category,

        @NotNull(message = "Measurement unit is required")
        MeasurementUnit measurementUnit

) {
}
