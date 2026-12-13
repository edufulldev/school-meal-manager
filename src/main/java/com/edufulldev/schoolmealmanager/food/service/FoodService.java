
package com.edufulldev.schoolmealmanager.food.service;

import com.edufulldev.schoolmealmanager.food.domain.Food;
import com.edufulldev.schoolmealmanager.food.domain.FoodCategory;
import com.edufulldev.schoolmealmanager.food.domain.MeasurementUnit;

import com.edufulldev.schoolmealmanager.food.dto.request.FoodCreateRequest;
import com.edufulldev.schoolmealmanager.food.dto.request.FoodUpdateRequest;
import com.edufulldev.schoolmealmanager.food.dto.response.FoodResponse;
import com.edufulldev.schoolmealmanager.food.dto.response.FoodStatisticsResponse;
import com.edufulldev.schoolmealmanager.food.exception.DuplicateFoodCodeException;
import com.edufulldev.schoolmealmanager.food.exception.FoodNotFoundException;
import com.edufulldev.schoolmealmanager.food.mapper.FoodMapper;
import com.edufulldev.schoolmealmanager.food.repository.FoodRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FoodService {

    private final FoodRepository repository;
    private final FoodMapper mapper;

    @Transactional
    public FoodResponse create(FoodCreateRequest request) {

        String code = request.code().trim();

        log.info("Creating food with code: {}", code);

        if (repository.existsByCode(code)) {

            log.warn("Duplicate food code: {}", code);

            throw new DuplicateFoodCodeException(code);
        }

        Food food = mapper.toEntity(request);

        Food savedFood = repository.saveAndFlush(food);

        log.info("Food persisted with ID: {}", savedFood.getId());

        return mapper.toResponse(savedFood);
    }

    public FoodResponse findById(UUID id) {

        log.debug("Finding food by ID: {}", id);

        return mapper.toResponse(findFoodOrThrow(id));
    }

    public FoodResponse findByCode(String code) {

        log.debug("Finding food by code: {}", code);

        return repository.findByCode(code.trim())
                .map(mapper::toResponse)
                .orElseThrow(() -> new FoodNotFoundException(code));
    }

    public Page<FoodResponse> findAll(Pageable pageable) {

        return repository.findAll(pageable)
                .map(mapper::toResponse);
    }

    public Page<FoodResponse> searchByName(
            String name, Pageable pageable) {

        return repository.findByNameContainingIgnoreCase(
                        name.trim(), pageable)
                .map(mapper::toResponse);
    }

    public Page<FoodResponse> findByActive(
            boolean active, Pageable pageable) {

        return repository.findByActive(active, pageable)
                .map(mapper::toResponse);
    }

    public Page<FoodResponse> findByCategory(
            FoodCategory category, Pageable pageable) {

        return repository.findByCategory(category, pageable)
                .map(mapper::toResponse);
    }

    public Page<FoodResponse> findByMeasurementUnit(
            MeasurementUnit measurementUnit,
            Pageable pageable) {

        return repository.findByMeasurementUnit(
                        measurementUnit, pageable)
                .map(mapper::toResponse);
    }

    public Page<FoodResponse> findActiveFoodsByCategory(
            FoodCategory category, Pageable pageable) {

        return repository.findActiveFoodsByCategory(
                        category, pageable)
                .map(mapper::toResponse);
    }

    @Transactional
    public FoodResponse update(
            UUID id, FoodUpdateRequest request) {

        log.info("Updating food: {}", id);

        Food food = findFoodOrThrow(id);

        food.update(request.name(), request.category());

        repository.flush();

        return mapper.toResponse(food);
    }

    @Transactional
    public FoodResponse activate(UUID id) {

        log.info("Activating food: {}", id);

        Food food = findFoodOrThrow(id);

        food.activate();

        repository.flush();

        return mapper.toResponse(food);
    }

    @Transactional
    public FoodResponse deactivate(UUID id) {

        log.info("Deactivating food: {}", id);

        Food food = findFoodOrThrow(id);

        food.deactivate();

        repository.flush();

        return mapper.toResponse(food);
    }

    public FoodStatisticsResponse getStatistics() {

        long totalFoods = repository.count();
        long activeFoods = repository.countActiveFoodsNative();
        long inactiveFoods = repository.countByActive(false);

        Map<FoodCategory, Long> foodsByCategory =
                new EnumMap<>(FoodCategory.class);

        repository.countFoodsGroupedByCategory()
                .forEach(projetion -> foodsByCategory.put(
                        FoodCategory.valueOf(projetion.getCategory()),
                        projetion.getTotal()
                ));

        return new FoodStatisticsResponse(
                totalFoods,
                activeFoods,
                inactiveFoods,
                foodsByCategory
        );
    }

    private Food findFoodOrThrow(UUID id) {

        return repository.findById(id)
                .orElseThrow(() -> {

                    log.warn("Food not found: {}", id);

                    return new FoodNotFoundException(id.toString());
                });
    }
}
