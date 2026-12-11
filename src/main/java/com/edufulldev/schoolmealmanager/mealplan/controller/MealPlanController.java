package com.edufulldev.schoolmealmanager.mealplan.controller;

import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealPlanStatus;
import com.edufulldev.schoolmealmanager.mealplan.domain.enums.MealType;
import com.edufulldev.schoolmealmanager.mealplan.dto.request.MealPlanCreateRequest;
import com.edufulldev.schoolmealmanager.mealplan.dto.request.MealPlanItemCreateRequest;
import com.edufulldev.schoolmealmanager.mealplan.dto.response.MealPlanResponse;
import com.edufulldev.schoolmealmanager.mealplan.dto.response.MealPlanStatisticsResponse;
import com.edufulldev.schoolmealmanager.mealplan.service.MealPlanService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/meal-plans")
@RequiredArgsConstructor
@Tag(name = "Meal Plans", description = "Meal planning management")
public class MealPlanController {

    private final MealPlanService service;

    @PostMapping
    public ResponseEntity<MealPlanResponse> create(@Valid @RequestBody MealPlanCreateRequest request) {

        MealPlanResponse response = service.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MealPlanResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<MealPlanResponse>> findAll(

            @RequestParam(required = false)
            UUID schoolId,

            @RequestParam(required = false)
            MealPlanStatus status,

            @RequestParam(required = false)
            MealType mealType,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            @PageableDefault(
                    size = 20,
                    sort = "mealDate",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                service.findAll(
                        schoolId,
                        status,
                        mealType,
                        startDate,
                        endDate,
                        pageable
                )
        );
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<MealPlanResponse> addItem(
            @PathVariable UUID id,
            @Valid @RequestBody MealPlanItemCreateRequest request
    ) {

        return ResponseEntity.ok(service.addItem(id, request));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<MealPlanResponse> removeItem(
            @PathVariable UUID id,
            @PathVariable UUID itemId
    ) {

        return ResponseEntity.ok(service.removeItem(id, itemId));
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<MealPlanResponse> approve(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(service.approve(id));
    }

    @PatchMapping("/{id}/execute")
    public ResponseEntity<MealPlanResponse> execute(@PathVariable UUID id) {

        return ResponseEntity.ok(service.execute(id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<MealPlanResponse> cancel(@PathVariable UUID id) {

        return ResponseEntity.ok(service.cancel(id));
    }

    @GetMapping("/statistics")
    public ResponseEntity<MealPlanStatisticsResponse> getStatistics() {

        return ResponseEntity.ok(service.getStatistics());
    }
}