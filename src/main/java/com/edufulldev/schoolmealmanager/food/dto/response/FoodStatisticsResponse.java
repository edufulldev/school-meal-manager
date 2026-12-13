package com.edufulldev.schoolmealmanager.food.dto.response;

import com.edufulldev.schoolmealmanager.food.domain.FoodCategory;

import java.util.Map;

public record FoodStatisticsResponse(

        long totalFoods,
        long activeFoods,
        long inactiveFoods,
        Map<FoodCategory, Long> foodsByCategory
) {
}
