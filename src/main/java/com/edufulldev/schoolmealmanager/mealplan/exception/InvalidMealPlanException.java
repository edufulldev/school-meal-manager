package com.edufulldev.schoolmealmanager.mealplan.exception;

import com.edufulldev.schoolmealmanager.shared.exception.BusinessException;

public class InvalidMealPlanException extends BusinessException {
    public InvalidMealPlanException(String message) {
        super(message);
    }
}
