
package com.edufulldev.schoolmealmanager.stock.specification;

import com.edufulldev.schoolmealmanager.stock.domain.entity.StockMovement;
import com.edufulldev.schoolmealmanager.stock.domain.enums.MovementType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class StockMovementSpecification {

    private StockMovementSpecification() {
    }

    public static Specification<StockMovement> filter(
            UUID foodId,
            MovementType movementType,
            LocalDate startDate,
            LocalDate endDate) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (foodId != null) {
                predicates.add(criteriaBuilder.equal(root.get("food").get("id"), foodId));
            }

            if (movementType != null) {

                predicates.add(criteriaBuilder.equal(root.get("movementType"), movementType));
            }

            if (startDate != null) {

                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.<LocalDateTime>get("createdAt"),
                        startDate.atStartOfDay())
                );
            }

            if (endDate != null) {

                predicates.add(
                        criteriaBuilder.lessThan(root.<LocalDateTime>get("createdAt"),
                                endDate.plusDays(1).atStartOfDay())
                );
            }

            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
