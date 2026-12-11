package com.edufulldev.schoolmealmanager.stock.exception;

import com.edufulldev.schoolmealmanager.shared.exception.BusinessException;

import java.math.BigDecimal;

public class InsufficientStockException extends BusinessException {

    public InsufficientStockException(BigDecimal available, BigDecimal requested) {

        super("Insufficient stock. Available: " + available + ", requested: " + requested);
    }
}
