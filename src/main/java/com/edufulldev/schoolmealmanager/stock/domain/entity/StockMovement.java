package com.edufulldev.schoolmealmanager.stock.domain.entity;

import com.edufulldev.schoolmealmanager.food.domain.Food;
import com.edufulldev.schoolmealmanager.stock.domain.enums.MovementType;
import com.edufulldev.schoolmealmanager.stock.exception.InvalidStockMovementException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Entity
@Table(name = "stock_movements", schema = "school_meal")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "food_id", nullable = false, updatable = false)
    private Food food;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false,
            length = 10, updatable = false)
    private MovementType movementType;

    @Column(nullable = false, precision = 12, scale = 3, updatable = false)
    private BigDecimal quantity;

    @Column(length = 255, columnDefinition = "NVARCHAR(255)", updatable = false)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public StockMovement(
            Food food,
            MovementType movementType,
            BigDecimal quantity,
            String description) {

        validateFood(food);
        validateMovementType(movementType);
        validateQuantity(quantity);
        validateDescription(description);

        this.food = food;
        this.movementType = movementType;
        this.quantity = quantity;
        this.description = description == null
                ? null : description.trim();
    }
    private void validateFood(Food food) {
        if (food == null) {
            throw new InvalidStockMovementException("Food is required");
        }
        if (!food.isActive()) {
            throw new InvalidStockMovementException("Food must be active");
        }
    }
    private void validateMovementType(MovementType movementType) {

        if (movementType == null) {
            throw new InvalidStockMovementException("Movement type is required");
        }
    }
    private void validateQuantity(BigDecimal quantity) {

        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {

            throw new InvalidStockMovementException("Quantity must be greater than zero");
        }
        if (quantity.stripTrailingZeros().scale() > 3) {

            throw new InvalidStockMovementException("Quantity cannot exceed 3 decimal places");
        }
        if (quantity.compareTo(new BigDecimal("999999999.999")) > 0) {


            throw new InvalidStockMovementException("Quantity exceeds the maximum allowed value");
        }
    }

    private void validateDescription(String description) {

        if (description != null && description.length() > 255) {

            throw new InvalidStockMovementException("Description cannot exceed 255 characters");
        }
    }

    @PrePersist
    private void prePersist() {

        this.createdAt = LocalDateTime.now(ZoneOffset.UTC);
    }

}
