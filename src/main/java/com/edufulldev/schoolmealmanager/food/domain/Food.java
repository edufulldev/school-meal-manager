package com.edufulldev.schoolmealmanager.food.domain;

import com.edufulldev.schoolmealmanager.food.exception.InvalidFoodException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Entity
@Table(name = "foods", schema = "school_meal")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Food {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150, columnDefinition = "NVARCHAR(150)")
    private String name;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FoodCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "measurement_unit", nullable = false, length = 20)
    private MeasurementUnit measurementUnit;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Food(
            String name,
            String code,
            FoodCategory category,
            MeasurementUnit measurementUnit
    ) {
        validateName(name);
        validateCode(code);
        validateCategory(category);
        validateMeasurementUnit(measurementUnit);

        this.name = name.trim();
        this.code = code.trim();
        this.category = category;
        this.measurementUnit = measurementUnit;
        this.active = true;

    }

    public void update(String name, FoodCategory category) {

        validateName(name);
        validateCategory(category);

        this.name = name.trim();
        this.category = category;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private void validateName(String name) {

        if (name == null || name.isBlank()) {
            throw new InvalidFoodException("Food name is required");
        }
        if (name.trim().length() > 150) {
            throw new InvalidFoodException("Food name cannot exceed 150 characters");
        }
    }
    private void validateCode(String code) {

        if (code == null || code.isBlank()) {
            throw new InvalidFoodException("Food code is required");
        }
        if (code.trim().length() > 30) {
            throw new InvalidFoodException("Food code cannot exceed 30 characters");
        }
    }
    private void validateCategory(FoodCategory category) {

        if (category == null) {
            throw new InvalidFoodException("Food category is required");
        }
    }
    private void validateMeasurementUnit(
            MeasurementUnit measurementUnit) {

        if (measurementUnit == null) {
            throw new InvalidFoodException("Measurement unit is required");}
    }

    @PrePersist
    private void prePersist() {

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    private void preUpdate() {
        this.updatedAt = LocalDateTime.now(ZoneOffset.UTC);
    }
}
