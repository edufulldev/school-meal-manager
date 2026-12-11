package com.edufulldev.schoolmealmanager.stock.dto.response;

import com.edufulldev.schoolmealmanager.food.domain.MeasurementUnit;
import com.edufulldev.schoolmealmanager.stock.domain.enums.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record StockMovementResponse(

        UUID id,
        UUID foodId,
        String foodName,
        String foodCode,
        MovementType movementType,
        BigDecimal quantity,
        MeasurementUnit measurementUnit,
        String description,
        LocalDateTime createdAt
) {
}
