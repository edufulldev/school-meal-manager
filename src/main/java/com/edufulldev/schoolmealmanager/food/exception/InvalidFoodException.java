package com.edufulldev.schoolmealmanager.food.exception;

import com.edufulldev.schoolmealmanager.shared.exception.BusinessException;

public class InvalidFoodException extends BusinessException {

    public InvalidFoodException(String message) {
        super(message);
    }
}
