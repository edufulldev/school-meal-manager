package com.edufulldev.schoolmealmanager.stock.repository;

import com.edufulldev.schoolmealmanager.stock.domain.entity.StockMovement;
import com.edufulldev.schoolmealmanager.stock.domain.enums.MovementType;
import com.edufulldev.schoolmealmanager.stock.projection.StockBalanceProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface StockMovementRepository extends
        JpaRepository<StockMovement, UUID>,
        JpaSpecificationExecutor<StockMovement> {

    @Query("""
        SELECT COALESCE(
            SUM(
                CASE
                    WHEN s.movementType = :entryType
                    THEN s.quantity
                    ELSE -s.quantity
                END
            ), 0
        )
        FROM StockMovement s
        WHERE s.food.id = :foodId
        """)
    BigDecimal calculateBalance(
            @Param("foodId") UUID foodId,
            @Param("entryType") MovementType entryType);

    @Query(value = """
            SELECT ISNULL(
                SUM(
                    CASE
                        WHEN movement_type = 'ENTRY'
                        THEN quantity
                        ELSE -quantity
                    END
                ), 0
            )
            FROM school_meal.stock_movements
            WHERE food_id = :foodId
            """, nativeQuery = true)
    BigDecimal calculateBalanceNative(@Param("foodId") UUID foodId);

    @Query(value = """
        SELECT
            f.id AS foodId,
            f.name AS foodName,
            f.code AS foodCode,
            f.measurement_unit AS measurementUnit,
            ISNULL(SUM(
                CASE
                    WHEN sm.movement_type = 'ENTRY'
                        THEN sm.quantity
                    WHEN sm.movement_type = 'EXIT'
                        THEN -sm.quantity
                    ELSE 0
                END
            ), 0) AS balance
        FROM school_meal.foods f
        LEFT JOIN school_meal.stock_movements sm
            ON sm.food_id = f.id
        GROUP BY
            f.id,
            f.name,
            f.code,
            f.measurement_unit
        ORDER BY f.name
        """, nativeQuery = true)
    List<StockBalanceProjection> findAllBalances();
}