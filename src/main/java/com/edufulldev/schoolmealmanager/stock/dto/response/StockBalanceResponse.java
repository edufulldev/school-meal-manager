package com.edufulldev.schoolmealmanager.stock.dto.response;

import com.edufulldev.schoolmealmanager.food.domain.MeasurementUnit;

import java.math.BigDecimal;
import java.util.UUID;

public record StockBalanceResponse(

        UUID foodId,
        String foodName,
        String foodCode,
        MeasurementUnit measurementUnit,
        BigDecimal balance
) {
}
