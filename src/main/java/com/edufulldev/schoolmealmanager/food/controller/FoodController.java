package com.edufulldev.schoolmealmanager.food.controller;

import com.edufulldev.schoolmealmanager.food.domain.FoodCategory;
import com.edufulldev.schoolmealmanager.food.domain.MeasurementUnit;
import com.edufulldev.schoolmealmanager.food.dto.request.FoodCreateRequest;
import com.edufulldev.schoolmealmanager.food.dto.request.FoodUpdateRequest;
import com.edufulldev.schoolmealmanager.food.dto.response.FoodResponse;
import com.edufulldev.schoolmealmanager.food.dto.response.FoodStatisticsResponse;
import com.edufulldev.schoolmealmanager.food.service.FoodService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/foods")
@RequiredArgsConstructor
@Tag(name = "Foods", description = "Food management")
public class FoodController {

    private final FoodService service;

    @PostMapping
    public ResponseEntity<FoodResponse> create(@Valid @RequestBody FoodCreateRequest request) {

        FoodResponse response = service.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FoodResponse> findById(@PathVariable UUID id) {

        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<FoodResponse> findByCode(@PathVariable String code) {

        return ResponseEntity.ok(service.findByCode(code));
    }

    @GetMapping
    public ResponseEntity<Page<FoodResponse>> findAll(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        return ResponseEntity.ok(service.findAll(pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<FoodResponse>> searchByName(
            @RequestParam @NotBlank String name,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        return ResponseEntity.ok(service.searchByName(name, pageable));
    }

    @GetMapping("/status")
    public ResponseEntity<Page<FoodResponse>> findByActive(
            @RequestParam boolean active,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        return ResponseEntity.ok(service.findByActive(active, pageable));
    }

    @GetMapping("/category")
    public ResponseEntity<Page<FoodResponse>> findByCategory(
            @RequestParam FoodCategory category,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        return ResponseEntity.ok(service.findByCategory(category, pageable));
    }

    @GetMapping("/measurement-unit")
    public ResponseEntity<Page<FoodResponse>> findByMeasurementUnit(
            @RequestParam MeasurementUnit measurementUnit,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        return ResponseEntity.ok(
                service.findByMeasurementUnit(measurementUnit, pageable));
    }

    @GetMapping("/active/category")
    public ResponseEntity<Page<FoodResponse>> findActiveFoodsByCategory(
            @RequestParam FoodCategory category,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        return ResponseEntity.ok(
                service.findActiveFoodsByCategory(category, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FoodResponse> update(
            @PathVariable UUID id, @Valid @RequestBody FoodUpdateRequest request) {

        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<FoodResponse> activate(@PathVariable UUID id) {

        return ResponseEntity.ok(service.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<FoodResponse> deactivate(@PathVariable UUID id) {

        return ResponseEntity.ok(service.deactivate(id));
    }

    @GetMapping("/statistics")
    public ResponseEntity<FoodStatisticsResponse> getStatistics() {

        return ResponseEntity.ok(service.getStatistics());
    }
}
