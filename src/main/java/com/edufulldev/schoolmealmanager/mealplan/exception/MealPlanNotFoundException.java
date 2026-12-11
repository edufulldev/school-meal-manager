package com.edufulldev.schoolmealmanager.mealplan.exception;

import com.edufulldev.schoolmealmanager.shared.exception.BusinessException;

public class MealPlanNotFoundException extends BusinessException {

    public MealPlanNotFoundException(String identifier) {
        super("Meal plan not found: " + identifier);
    }
}
