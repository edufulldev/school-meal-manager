package com.edufulldev.schoolmealmanager.food.dto.request;

import com.edufulldev.schoolmealmanager.food.domain.FoodCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FoodUpdateRequest(

        @NotBlank(message = "Food name is required")
        @Size(max = 150)
        String name,

        @NotNull(message = "Food category is required")
        FoodCategory category
) {
}
