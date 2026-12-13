
package com.edufulldev.schoolmealmanager.school.controller;

import com.edufulldev.schoolmealmanager.school.dto.SchoolCreateRequest;
import com.edufulldev.schoolmealmanager.school.dto.SchoolUpdateRequest;
import com.edufulldev.schoolmealmanager.school.dto.SchoolResponse;
import com.edufulldev.schoolmealmanager.school.dto.SchoolStatisticsResponse;
import com.edufulldev.schoolmealmanager.school.service.SchoolService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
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
@RequestMapping("/api/schools")
@RequiredArgsConstructor
@Tag(name = "Schools", description = "School management")
public class SchoolController {

    private final SchoolService service;

    @PostMapping
    public ResponseEntity<SchoolResponse> create(
            @Valid @RequestBody SchoolCreateRequest request) {

        SchoolResponse response = service.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SchoolResponse> findById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<SchoolResponse> findByCode(
            @PathVariable String code) {

        return ResponseEntity.ok(service.findByCode(code));
    }

    @GetMapping
    public ResponseEntity<Page<SchoolResponse>> findAll(
            @PageableDefault(size = 20, sort = "name")
            Pageable pageable) {

        return ResponseEntity.ok(service.findAll(pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<SchoolResponse>> searchByName(
            @RequestParam @NotBlank String name,
            @PageableDefault(size = 20, sort = "name")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.searchByName(name, pageable)
        );
    }

    @GetMapping("/status")
    public ResponseEntity<Page<SchoolResponse>> findByActive(
            @RequestParam boolean active,
            @PageableDefault(size = 20, sort = "name")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.findByActive(active, pageable)
        );
    }

    @GetMapping("/minimum-students")
    public ResponseEntity<Page<SchoolResponse>> findByMinimumStudents(
            @RequestParam @PositiveOrZero int minimum,
            @PageableDefault(size = 20, sort = "name")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.findByMinimumStudents(minimum, pageable)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<SchoolResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody SchoolUpdateRequest request) {

        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<SchoolResponse> activate(
            @PathVariable UUID id) {

        return ResponseEntity.ok(service.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<SchoolResponse> deactivate(
            @PathVariable UUID id) {

        return ResponseEntity.ok(service.deactivate(id));
    }

    @GetMapping("/statistics")
    public ResponseEntity<SchoolStatisticsResponse> getStatistics() {

        return ResponseEntity.ok(service.getStatistics());
    }
}
