package com.edufulldev.schoolmealmanager.food.repository;

import com.edufulldev.schoolmealmanager.food.domain.Food;
import com.edufulldev.schoolmealmanager.food.domain.FoodCategory;
import com.edufulldev.schoolmealmanager.food.domain.MeasurementUnit;
import com.edufulldev.schoolmealmanager.food.projection.FoodCategoryCountProjection;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FoodRepository extends JpaRepository<Food, UUID> {

    Optional<Food> findByCode(String code);
    boolean existsByCode(String code);

    Page<Food> findByActive(boolean active, Pageable pageable);
    Page<Food>findByCategory(FoodCategory category, Pageable pageable);
    Page<Food> findByMeasurementUnit(MeasurementUnit measurementUnit, Pageable pageable);
    Page<Food> findByNameContainingIgnoreCase(String name, Pageable pageable);

    long countByActive(boolean active);
    long countByCategory(FoodCategory category);

    @Query("""
            SELECT f FROM Food f
            WHERE f.active = true
            AND f.category = :category
            """)
    Page<Food> findActiveFoodsByCategory(
            @Param("category") FoodCategory category, Pageable pageable);

    @Query(value = """
            SELECT COUNT_BIG(*)
            FROM school_meal.foods
            WHERE active = 1
            """, nativeQuery = true)
    long countActiveFoodsNative();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT f
        FROM Food f
        WHERE f.id = :id
        """)
    Optional<Food> findByIdForUpdate(@Param("id") UUID id);

    @Query(value = """
        SELECT
            category AS category,
            COUNT_BIG(*) AS total
        FROM school_meal.foods
        GROUP BY category
        """, nativeQuery = true)
    List<FoodCategoryCountProjection> countFoodsGroupedByCategory();
}
