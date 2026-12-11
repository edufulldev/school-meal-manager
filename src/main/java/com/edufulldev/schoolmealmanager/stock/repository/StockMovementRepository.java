package com.edufulldev.schoolmealmanager.stock.repository;

import com.edufulldev.schoolmealmanager.stock.domain.entity.StockMovement;
import com.edufulldev.schoolmealmanager.stock.domain.enums.MovementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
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
}