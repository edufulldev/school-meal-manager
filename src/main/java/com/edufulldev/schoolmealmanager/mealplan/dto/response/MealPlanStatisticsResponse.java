package com.edufulldev.schoolmealmanager.mealplan.dto.response;

public record MealPlanStatisticsResponse(

        long totalMealPlans,
        long draftMealPlans,
        long approvedMealPlans,
        long executedMealPlans,
        long cancelledMealPlans,
        long totalServedStudents
) {
}
