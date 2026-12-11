package com.edufulldev.schoolmealmanager.mealplan.domain.entity;

import com.edufulldev.schoolmealmanager.school.domain.School;
import com.edufulldev.schoolmealmanager.food.domain.Food;
import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealPlanStatus;
import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealType;
import com.edufulldev.schoolmealmanager.mealplan.exception.InvalidMealPlanException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@Table(name = "meal_plans", schema = "school_meal")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MealPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    @Column(name = "meal_date", nullable = false)
    private LocalDate mealDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false, length = 20)
    private MealType mealType;

    @Column(name = "student_count", nullable = false)
    private int studentCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MealPlanStatus status;

    @OneToMany(
            mappedBy = "mealPlan",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<MealPlanItem> items = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public MealPlan(
            School school,
            LocalDate mealDate,
            MealType mealType
    ) {
        validateSchool(school);
        validateMealDate(mealDate);
        validateMealType(mealType);

        this.school = school;
        this.mealDate = mealDate;
        this.mealType = mealType;
        this.studentCount = school.getStudentCount();
        this.status = MealPlanStatus.DRAFT;
    }

    public List<MealPlanItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void addItem(
            Food food,
            BigDecimal quantityPerStudent
    ) {
        validateDraft();

        MealPlanItem item = new MealPlanItem(
                this,
                food,
                quantityPerStudent
        );

        boolean duplicated = items.stream()
                .anyMatch(existing ->
                        existing.getFood().getId()
                                .equals(food.getId()));

        if (duplicated) {
            throw new InvalidMealPlanException(
                    "Food already exists in this meal plan"
            );
        }

        items.add(item);
    }

    public void removeItem(UUID itemId) {
        validateDraft();

        boolean removed = items.removeIf(
                item -> itemId.equals(item.getId())
        );

        if (!removed) {
            throw new InvalidMealPlanException(
                    "Meal plan item not found: " + itemId
            );
        }
    }

    public void approve() {
        validateDraft();
        validateSchool(school);

        if (items.isEmpty()) {
            throw new InvalidMealPlanException(
                    "Meal plan must contain at least one item"
            );
        }

        this.status = MealPlanStatus.APPROVED;
    }

    public void execute() {
        if (status != MealPlanStatus.APPROVED) {
            throw new InvalidMealPlanException(
                    "Only approved meal plans can be executed"
            );
        }

        if (!school.isActive()) {
            throw new InvalidMealPlanException(
                    "School must be active"
            );
        }

        this.status = MealPlanStatus.EXECUTED;
    }

    public void cancel() {
        if (status != MealPlanStatus.DRAFT
                && status != MealPlanStatus.APPROVED) {
            throw new InvalidMealPlanException(
                    "Meal plan cannot be cancelled"
            );
        }

        this.status = MealPlanStatus.CANCELLED;
    }

    private void validateDraft() {
        if (status != MealPlanStatus.DRAFT) {
            throw new InvalidMealPlanException(
                    "Only draft meal plans can be modified"
            );
        }
    }

    private void validateSchool(School school) {
        if (school == null) {
            throw new InvalidMealPlanException(
                    "School is required"
            );
        }

        if (!school.isActive()) {
            throw new InvalidMealPlanException(
                    "School must be active"
            );
        }

        if (school.getStudentCount() <= 0) {
            throw new InvalidMealPlanException(
                    "School must have at least one student"
            );
        }
    }

    private void validateMealDate(LocalDate mealDate) {
        if (mealDate == null) {
            throw new InvalidMealPlanException(
                    "Meal date is required"
            );
        }
    }

    private void validateMealType(MealType mealType) {
        if (mealType == null) {
            throw new InvalidMealPlanException(
                    "Meal type is required"
            );
        }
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