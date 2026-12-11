package com.edufulldev.schoolmealmanager.mealplan.mapper;

import com.edufulldev.schoolmealmanager.mealplan.domain.entity.MealPlan;
import com.edufulldev.schoolmealmanager.mealplan.domain.entity.MealPlanItem;

import com.edufulldev.schoolmealmanager.mealplan.dto.request.MealPlanCreateRequest;
import com.edufulldev.schoolmealmanager.mealplan.dto.response.MealPlanItemResponse;
import com.edufulldev.schoolmealmanager.mealplan.dto.response.MealPlanResponse;
import com.edufulldev.schoolmealmanager.school.domain.School;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MealPlanMapper {

    @Mapping(target = "schoolId", source = "school.id")
    @Mapping(target = "schoolName", source = "school.name")
    @Mapping(target = "schoolCode", source = "school.code")
    MealPlanResponse toResponse(MealPlan mealPlan);

    @Mapping(target = "foodId", source = "food.id")
    @Mapping(target = "foodName", source = "food.name")
    @Mapping(target = "foodCode", source = "food.code")
    @Mapping(target = "measurementUnit", source = "food.measurementUnit")
    MealPlanItemResponse toItemResponse(MealPlanItem item);

    default MealPlan toEntity(
            MealPlanCreateRequest request,
            School school
    ) {
        return new MealPlan(
                school,
                request.mealDate(),
                request.mealType()
        );
    }
}