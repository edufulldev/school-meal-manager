package com.edufulldev.schoolmealmanager.mealplan.repository;

import com.edufulldev.schoolmealmanager.mealplan.domain.entity.MealPlanItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MealPlanItemRepository extends JpaRepository<MealPlanItem, UUID> {

    List<MealPlanItem> findByMealPlanId(UUID mealPlanId);
}
