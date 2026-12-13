package com.edufulldev.schoolmealmanager.stock.service;

import com.edufulldev.schoolmealmanager.food.domain.Food;
import com.edufulldev.schoolmealmanager.food.domain.MeasurementUnit;
import com.edufulldev.schoolmealmanager.food.exception.FoodNotFoundException;
import com.edufulldev.schoolmealmanager.food.repository.FoodRepository;
import com.edufulldev.schoolmealmanager.stock.domain.entity.StockMovement;
import com.edufulldev.schoolmealmanager.stock.domain.enums.MovementType;
import com.edufulldev.schoolmealmanager.stock.dto.request.StockMovementCreateRequest;
import com.edufulldev.schoolmealmanager.stock.dto.response.StockBalanceResponse;
import com.edufulldev.schoolmealmanager.stock.dto.response.StockMovementResponse;
import com.edufulldev.schoolmealmanager.stock.exception.InsufficientStockException;
import com.edufulldev.schoolmealmanager.stock.exception.InvalidStockMovementException;
import com.edufulldev.schoolmealmanager.stock.exception.StockMovementNotFoundException;
import com.edufulldev.schoolmealmanager.stock.mapper.StockMovementMapper;
import com.edufulldev.schoolmealmanager.stock.repository.StockMovementRepository;
import com.edufulldev.schoolmealmanager.stock.specification.StockMovementSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockService {

    private final StockMovementRepository repository;
    private final FoodRepository foodRepository;
    private final StockMovementMapper mapper;

    @Transactional
    public StockMovementResponse createMovement(StockMovementCreateRequest request) {

        log.info("Creating stock movement. Food: {}, type: {}, quantity: {}",
                request.foodId(),
                request.movementType(),
                request.quantity());

        Food food = foodRepository.findByIdForUpdate(request.foodId())
                .orElseThrow(() -> new FoodNotFoundException(
                        request.foodId().toString()
                ));
        StockMovement movement = mapper.toEntity(request, food);

        if(movement.getMovementType() == MovementType.EXIT) {
            validateAvailableStock(food.getId(), movement.getQuantity());
        }
        StockMovement saved = repository.saveAndFlush(movement);

        log.info("Stock movement created successfully. ID: {}", saved.getId());

        return mapper.toResponse(saved);
    }

    public StockMovementResponse findById(UUID id) {

        log.debug("Searching stock movement by ID: {}", id);
        StockMovement movement = repository.findById(id)
                .orElseThrow(() -> new StockMovementNotFoundException(id.toString()));

        return mapper.toResponse(movement);
    }

    public Page<StockMovementResponse> findAll(
            UUID foodId,
            MovementType movementType,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    ) {

        validateDateRange(startDate, endDate);

        log.debug("Searching stock movements. Food: {}, type: {}, start: {}, end: {}",
                foodId, movementType, startDate, endDate);

        Specification<StockMovement> specification = StockMovementSpecification.filter(
                foodId,
                movementType,
                startDate,
                endDate
        );

        return repository.findAll(specification, pageable).map(mapper::toResponse);
    }

    public StockBalanceResponse getBalance(UUID foodId) {

        log.debug("Calculating stock balance for food: {}", foodId);
        Food food = findFoodOrThrow(foodId);

        BigDecimal balance = repository.calculateBalanceNative(foodId);

        return mapper.toBalanceResponse(food, balance);
    }

    public List<StockBalanceResponse> getAllBalances() {
        log.debug("Retrieving all stock balances");

        return repository.findAllBalances()
                .stream()
                .map(projection -> new StockBalanceResponse(
                        projection.getFoodId(),
                        projection.getFoodName(),
                        projection.getFoodCode(),
                        MeasurementUnit.valueOf(
                                projection.getMeasurementUnit()
                        ),
                        projection.getBalance()
                ))
                .toList();
    }

    private void validateAvailableStock(
            UUID foodId, BigDecimal requestedQuantity) {

        BigDecimal availableBalance = repository.calculateBalanceNative(foodId);

        if (availableBalance.compareTo(requestedQuantity) < 0) {

            log.warn("Insufficient stock. Food: {}, available: {}, requested: {}",
                    foodId, availableBalance, requestedQuantity);

            throw new InsufficientStockException(availableBalance, requestedQuantity);
        }
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {

        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {

            throw new InvalidStockMovementException("Start date cannot be after end date");
        }
    }
    private Food findFoodOrThrow(UUID foodId) {

        return foodRepository.findById(foodId)
                .orElseThrow(() -> new FoodNotFoundException(foodId.toString()));
    }
}
