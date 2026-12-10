package com.edufulldev.schoolmealmanager.food.exception;

import com.edufulldev.schoolmealmanager.shared.exception.BusinessException;

public class FoodNotFoundException extends BusinessException {
    public FoodNotFoundException(String identifier) {

        super("Food not found: " + identifier);
    }
}
