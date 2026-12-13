package com.edufulldev.schoolmealmanager.stock.exception;

import com.edufulldev.schoolmealmanager.shared.exception.BusinessException;

public class StockMovementNotFoundException extends BusinessException {
    public StockMovementNotFoundException(String identifier) {
        super("Stock movement not found: " + identifier);
    }
}
