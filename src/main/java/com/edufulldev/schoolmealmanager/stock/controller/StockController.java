
package com.edufulldev.schoolmealmanager.stock.controller;

import com.edufulldev.schoolmealmanager.stock.domain.enums.MovementType;

import com.edufulldev.schoolmealmanager.stock.dto.request.StockMovementCreateRequest;
import com.edufulldev.schoolmealmanager.stock.dto.response.StockBalanceResponse;
import com.edufulldev.schoolmealmanager.stock.dto.response.StockMovementResponse;
import com.edufulldev.schoolmealmanager.stock.service.StockService;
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
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
@Tag(name = "Stock", description = "Stock management")
public class StockController {

    private final StockService service;

    @PostMapping("/movements")
    public ResponseEntity<StockMovementResponse> createMovement(
            @Valid @RequestBody StockMovementCreateRequest request) {

        StockMovementResponse response =
                service.createMovement(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/movements/{id}")
    public ResponseEntity<StockMovementResponse> findById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/movements")
    public ResponseEntity<Page<StockMovementResponse>> findAll(

            @RequestParam(required = false)
            UUID foodId,

            @RequestParam(name = "type", required = false)
            MovementType movementType,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC)
            Pageable pageable) {

        return ResponseEntity.ok(
                service.findAll(
                        foodId,
                        movementType,
                        startDate,
                        endDate,
                        pageable
                )
        );
    }

    @GetMapping("/balance/{foodId}")
    public ResponseEntity<StockBalanceResponse> getBalance(
            @PathVariable UUID foodId) {

        return ResponseEntity.ok(
                service.getBalance(foodId)
        );
    }

    @GetMapping("/balance")
    public ResponseEntity<List<StockBalanceResponse>> getAllBalances() {

        return ResponseEntity.ok(
                service.getAllBalances()
        );
    }
}
