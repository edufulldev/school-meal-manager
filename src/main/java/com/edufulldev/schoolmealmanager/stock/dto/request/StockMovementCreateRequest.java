package com.edufulldev.schoolmealmanager.stock.dto.request;

import com.edufulldev.schoolmealmanager.stock.domain.enums.MovementType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record StockMovementCreateRequest(

        @NotNull(message = "Food ID is required")
        UUID foodId,

        @NotNull(message = "Movement type is required")
        MovementType movementType,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        @Digits(integer = 9, fraction = 3)
        BigDecimal quantity,

        @Size(max = 255)
        String description
) {
}
