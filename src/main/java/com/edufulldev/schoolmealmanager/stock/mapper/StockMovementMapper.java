package com.edufulldev.schoolmealmanager.stock.mapper;

import com.edufulldev.schoolmealmanager.food.domain.Food;
import com.edufulldev.schoolmealmanager.stock.domain.entity.StockMovement;
import com.edufulldev.schoolmealmanager.stock.dto.request.StockMovementCreateRequest;
import com.edufulldev.schoolmealmanager.stock.dto.response.StockBalanceResponse;
import com.edufulldev.schoolmealmanager.stock.dto.response.StockMovementResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface StockMovementMapper {

    @Mapping(target = "foodId", source = "food.id")
    @Mapping(target = "foodName", source = "food.name")
    @Mapping(target = "foodCode", source = "food.code")
    @Mapping(target = "measurementUnit", source = "food.measurementUnit")
    StockMovementResponse toResponse(StockMovement movement);

    default StockMovement toEntity(StockMovementCreateRequest request, Food food) {

        return new StockMovement(
                food,
                request.movementType(),
                request.quantity(),
                request.description()
        );
    }

    @Mapping(target = "foodId", source = "food.id")
    @Mapping(target = "foodName", source = "food.name")
    @Mapping(target = "foodCode", source = "food.code")
    @Mapping(target = "measurementUnit", source = "food.measurementUnit")
    @Mapping(target = "balance", source = "balance")
    StockBalanceResponse toBalanceResponse(Food food, BigDecimal balance);
}
