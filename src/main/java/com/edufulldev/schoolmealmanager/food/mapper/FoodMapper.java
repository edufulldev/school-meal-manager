package com.edufulldev.schoolmealmanager.food.mapper;

import com.edufulldev.schoolmealmanager.food.domain.Food;
import com.edufulldev.schoolmealmanager.food.dto.request.FoodCreateRequest;
import com.edufulldev.schoolmealmanager.food.dto.response.FoodResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FoodMapper {

    FoodResponse toResponse(Food food);

    default Food toEntity(FoodCreateRequest request) {

        return new Food(

                request.name(),
                request.code(),
                request.category(),
                request.measurementUnit()
        );
    }
}
