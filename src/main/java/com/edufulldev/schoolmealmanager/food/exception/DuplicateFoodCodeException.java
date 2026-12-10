package com.edufulldev.schoolmealmanager.food.exception;

import com.edufulldev.schoolmealmanager.shared.exception.BusinessException;

public class DuplicateFoodCodeException extends BusinessException {
    public DuplicateFoodCodeException(String code) {

        super("Food code already exists: " + code);
    }
}
