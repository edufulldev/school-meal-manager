package com.edufulldev.schoolmealmanager.mealplan.service;

import com.edufulldev.schoolmealmanager.food.domain.Food;
import com.edufulldev.schoolmealmanager.food.exception.FoodNotFoundException;
import com.edufulldev.schoolmealmanager.food.repository.FoodRepository;
import com.edufulldev.schoolmealmanager.mealplan.domain.entity.MealPlan;
import com.edufulldev.schoolmealmanager.mealplan.domain.entity.MealPlanItem;
import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealPlanStatus;
import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealType;
import com.edufulldev.schoolmealmanager.mealplan.dto.request.MealPlanCreateRequest;
import com.edufulldev.schoolmealmanager.mealplan.dto.request.MealPlanItemCreateRequest;
import com.edufulldev.schoolmealmanager.mealplan.dto.response.MealPlanResponse;
import com.edufulldev.schoolmealmanager.mealplan.dto.response.MealPlanStatisticsResponse;
import com.edufulldev.schoolmealmanager.mealplan.exception.InvalidMealPlanException;
import com.edufulldev.schoolmealmanager.mealplan.exception.MealPlanNotFoundException;
import com.edufulldev.schoolmealmanager.mealplan.mapper.MealPlanMapper;
import com.edufulldev.schoolmealmanager.mealplan.repository.MealPlanRepository;
import com.edufulldev.schoolmealmanager.mealplan.specification.MealPlanSpecification;
import com.edufulldev.schoolmealmanager.school.domain.School;
import com.edufulldev.schoolmealmanager.school.exception.SchoolNotFoundException;
import com.edufulldev.schoolmealmanager.school.repository.SchoolRepository;
import com.edufulldev.schoolmealmanager.stock.domain.enums.MovementType;
import com.edufulldev.schoolmealmanager.stock.dto.request.StockMovementCreateRequest;
import com.edufulldev.schoolmealmanager.stock.exception.InsufficientStockException;
import com.edufulldev.schoolmealmanager.stock.service.StockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MealPlanService {

    private final MealPlanRepository repository;
    private final SchoolRepository schoolRepository;
    private final FoodRepository foodRepository;
    private final MealPlanMapper mapper;
    private final StockService stockService;

    @Transactional
    public MealPlanResponse create(MealPlanCreateRequest request) {

        log.info("Creating meal plan for school: {}", request.schoolId());

        School school = schoolRepository.findById(request.schoolId())
                .orElseThrow(() -> new SchoolNotFoundException(request.schoolId().toString()));

        MealPlan mealPlan = mapper.toEntity(request, school);
        MealPlan saved = repository.saveAndFlush(mealPlan);

        log.info("Meal plan created: {}", saved.getId());

        return mapper.toResponse(saved);
    }

    public MealPlanResponse findById(UUID id) {

        log.debug("Searching meal plan: {}", id);
        return mapper.toResponse(findMealPlanOrThrow(id));
    }

    public Page<MealPlanResponse> findAll(
            UUID schoolId,
            MealPlanStatus status,
            MealType mealType,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {

        validateDateRange(startDate, endDate);
        Specification<MealPlan> specification =
                MealPlanSpecification.filter(
                        schoolId,
                        status,
                        mealType,
                        startDate,
                        endDate
                );

        return repository.findAll(specification, pageable).map(mapper::toResponse);
    }

    @Transactional
    public MealPlanResponse addItem(UUID mealPlanId, MealPlanItemCreateRequest request) {

        log.info("Adding food {} to meal plan {}", request.foodId(), mealPlanId);
        MealPlan mealPlan = findMealPlanForUpdate(mealPlanId);

        Food food = foodRepository.findById(request.foodId()).orElseThrow(() ->
                new FoodNotFoundException(request.foodId().toString()));

        mealPlan.addItem(food, request.quantityPerStudent());
        repository.flush();

        return mapper.toResponse(mealPlan);
    }

    @Transactional
    public MealPlanResponse removeItem(UUID mealPlanId, UUID itemId) {


        log.info("Removing item {} from meal plan {}", itemId, mealPlanId);
        MealPlan mealPlan = findMealPlanForUpdate(mealPlanId);
        mealPlan.removeItem(itemId);
        repository.flush();

        return mapper.toResponse(mealPlan);
    }

    @Transactional
    public MealPlanResponse approve(UUID id) {

        log.info("Approving meal plan: {}", id);
        MealPlan mealPlan = findMealPlanForUpdate(id);
        mealPlan.approve();
        validateAvailableStock(mealPlan);
        repository.flush();
        log.info("Meal plan approved: {}", id);

        return mapper.toResponse(mealPlan);
    }

    @Transactional
    public MealPlanResponse execute(UUID id) {

        log.info("Executing meal plan: {}", id);
        MealPlan mealPlan = findMealPlanForUpdate(id);
        mealPlan.execute();

        mealPlan.getItems()
                .stream()
                .sorted(Comparator.comparing(item -> item.getFood().getId()))
                .forEach(item -> registerStockExit(mealPlan, item));
        repository.flush();
        log.info("Meal plan executed: {}", id);

        return mapper.toResponse(mealPlan);
    }

    @Transactional
    public MealPlanResponse cancel(UUID id) {

        log.info("Cancelling meal plan: {}", id);
        MealPlan mealPlan = findMealPlanForUpdate(id);
        mealPlan.cancel();
        repository.flush();

        return mapper.toResponse(mealPlan);
    }

    public MealPlanStatisticsResponse getStatistics() {

        return new MealPlanStatisticsResponse(
                repository.count(),
                repository.countByStatus(MealPlanStatus.DRAFT),
                repository.countByStatus(MealPlanStatus.APPROVED),
                repository.countByStatus(MealPlanStatus.EXECUTED),
                repository.countByStatus(MealPlanStatus.CANCELLED),
                repository.countTotalServedStudents()
        );
    }

    private void validateAvailableStock(MealPlan mealPlan) {

        for (MealPlanItem item : mealPlan.getItems()) {

            Food food = item.getFood();

            if (!food.isActive()) {
                throw new InvalidMealPlanException("Food must be active: " + food.getName());
            }

            BigDecimal available = stockService.getBalance(food.getId()).balance();
            BigDecimal required = item.getTotalQuantity();

            if (available.compareTo(required) < 0) {
                log.warn(
                        "Insufficient stock. Food: {}, available: {}, required: {}",
                        food.getId(),
                        available,
                        required
                );
                throw new InsufficientStockException(
                        available,
                        required
                );
            }
        }
    }

    private void registerStockExit(MealPlan mealPlan, MealPlanItem item) {

        StockMovementCreateRequest request =
                new StockMovementCreateRequest(
                        item.getFood().getId(),
                        MovementType.EXIT,
                        item.getTotalQuantity(),
                        "Meal plan execution: " + mealPlan.getId()
                );
        stockService.createMovement(request);
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {

        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new InvalidMealPlanException(
                    "Start date cannot be after end date");
        }
    }

    private MealPlan findMealPlanOrThrow(UUID id) {

        return repository.findById(id).orElseThrow(() -> new MealPlanNotFoundException(id.toString()));
    }

    private MealPlan findMealPlanForUpdate(UUID id) {

        return repository.findByIdForUpdate(id).orElseThrow(() ->
                new MealPlanNotFoundException(id.toString()));
    }
}
