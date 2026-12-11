package com.edufulldev.schoolmealmanager.stock.exception;

import com.edufulldev.schoolmealmanager.shared.exception.BusinessException;

public class InvalidStockMovementException extends BusinessException {
    public InvalidStockMovementException(String message) {

        super(message);
    }
}
