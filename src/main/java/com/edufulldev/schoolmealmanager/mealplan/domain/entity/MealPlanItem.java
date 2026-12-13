package com.edufulldev.schoolmealmanager.mealplan.domain.entity;

import com.edufulldev.schoolmealmanager.food.domain.Food;
import com.edufulldev.schoolmealmanager.mealplan.exception.InvalidMealPlanException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Getter
@Entity
@Table(name = "meal_plan_items", schema = "school_meal", uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_meal_plan_items_food",
                        columnNames = {"meal_plan_id", "food_id"}
                )
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MealPlanItem {

    private static final BigDecimal MAX_QUANTITY_PER_STUDENT =
            new BigDecimal("999999.999999");

    private static final BigDecimal MAX_TOTAL_QUANTITY =
            new BigDecimal("999999999.999");

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meal_plan_id", nullable = false)
    private MealPlan mealPlan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "food_id", nullable = false)
    private Food food;

    @Column(
            name = "quantity_per_student",
            nullable = false,
            precision = 12,
            scale = 6
    )
    private BigDecimal quantityPerStudent;

    @Column(
            name = "total_quantity",
            nullable = false,
            precision = 12,
            scale = 3
    )
    private BigDecimal totalQuantity;

    MealPlanItem(
            MealPlan mealPlan,
            Food food,
            BigDecimal quantityPerStudent) {

        validateMealPlan(mealPlan);
        validateFood(food);
        validateQuantity(quantityPerStudent);

        this.mealPlan = mealPlan;
        this.food = food;
        this.quantityPerStudent = quantityPerStudent;
        this.totalQuantity = calculateTotalQuantity();
    }

    private BigDecimal calculateTotalQuantity() {

        BigDecimal total = quantityPerStudent
                .multiply(BigDecimal.valueOf(
                                mealPlan.getStudentCount()))
                .setScale(3, RoundingMode.CEILING);

        if (total.compareTo(MAX_TOTAL_QUANTITY) > 0) {
            throw new InvalidMealPlanException(
                    "Total quantity exceeds the maximum allowed value");
        }
        return total;
    }

    private void validateMealPlan(MealPlan mealPlan) {
        if (mealPlan == null) {
            throw new InvalidMealPlanException("Meal plan is required");
        }
    }
    private void validateFood(Food food) {

        if (food == null) {
            throw new InvalidMealPlanException("Food is required");
        }
        if (!food.isActive()) {
            throw new InvalidMealPlanException("Food must be active");
        }
    }

    private void validateQuantity(BigDecimal quantity) {

        if (quantity == null
                || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidMealPlanException("Quantity per student must be greater than zero");
        }
        if (quantity.stripTrailingZeros().scale() > 6) {
            throw new InvalidMealPlanException("Quantity cannot exceed 6 decimal places");
        }
        if (quantity.compareTo(MAX_QUANTITY_PER_STUDENT) > 0) {
            throw new InvalidMealPlanException("Quantity exceeds the maximum allowed value" );
        }
    }
}
