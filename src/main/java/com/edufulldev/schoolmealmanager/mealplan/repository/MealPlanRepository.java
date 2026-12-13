package com.edufulldev.schoolmealmanager.mealplan.repository;

import com.edufulldev.schoolmealmanager.mealplan.domain.entity.MealPlan;
import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealPlanStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface MealPlanRepository extends JpaRepository<MealPlan, UUID>, JpaSpecificationExecutor<MealPlan> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            """
            SELECT m
            FROM MealPlan m
            WHERE m.id = :id
            """
    )
    Optional<MealPlan> findByIdForUpdate(@Param("id") UUID id);
    long countByStatus(MealPlanStatus status);

    @Query(value = """
            SELECT ISNULL(SUM(CAST(student_count AS BIGINT)), 0)
            FROM school_meal.meal_plans
            WHERE status = 'EXECUTED'
            """, nativeQuery = true)
    long countTotalServedStudents();
}
