package com.edufulldev.schoolmealmanager.mealplan.specification;

import com.edufulldev.schoolmealmanager.mealplan.domain.entity.MealPlan;
import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealPlanStatus;
import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class MealPlanSpecification {

    private MealPlanSpecification() {
    }

    public static Specification<MealPlan> filter(
            UUID schoolId,
            MealPlanStatus status,
            MealType mealType,
            LocalDate startDate,
            LocalDate endDate
    ) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (schoolId != null) {
                predicates.add(criteriaBuilder.equal(
                                root.get("school").get("id"), schoolId));
            }

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            if (mealType != null) {
                predicates.add(
                        criteriaBuilder.equal(root.get("mealType"), mealType));
            }

            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                                root.<LocalDate>get("mealDate"), startDate));
            }

            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                                root.<LocalDate>get("mealDate"), endDate));
            }

            return criteriaBuilder.and(
                    predicates.toArray(Predicate[]::new)
            );
        };
    }
}