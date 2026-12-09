package com.edufulldev.schoolmealmanager.school.service;

import com.edufulldev.schoolmealmanager.school.domain.School;
import com.edufulldev.schoolmealmanager.school.dto.SchoolCreateRequest;
import com.edufulldev.schoolmealmanager.school.dto.SchoolResponse;
import com.edufulldev.schoolmealmanager.school.dto.SchoolStatisticsResponse;
import com.edufulldev.schoolmealmanager.school.dto.SchoolUpdateRequest;
import com.edufulldev.schoolmealmanager.school.exception.DuplicateSchoolCodeException;
import com.edufulldev.schoolmealmanager.school.exception.SchoolNotFoundException;
import com.edufulldev.schoolmealmanager.school.mapper.SchoolMapper;
import com.edufulldev.schoolmealmanager.school.repository.SchoolRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SchoolService {

    private final SchoolRepository repository;
    private final SchoolMapper mapper;

    @Transactional
    public SchoolResponse create(SchoolCreateRequest request) {

        String code = request.code().trim();
        log.info("Creating school with code: {}", code);

        if(repository.existsByCode(code)) {
            log.warn("Duplicate school code: {}", code);
            throw new DuplicateSchoolCodeException(code);
        }
        School school = mapper.toEntity(request);
        School savedSchool = repository.saveAndFlush(school);
        log.info("School persisted with ID: {}", savedSchool.getId());

        return mapper.toResponse(savedSchool);
    }

    public SchoolResponse findById(UUID id) {
        log.debug("Finding school by ID: {}", id);

        return mapper.toResponse(findSchoolOrThrow(id));
    }
    public SchoolResponse findByCode(String code) {
        log.debug("Finding school by code: {}", code);

        return repository.findByCode(code.trim())
                .map(mapper::toResponse)
                .orElseThrow(() -> new SchoolNotFoundException(code));
    }

    public Page<SchoolResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    public Page<SchoolResponse> searchByName(String name, Pageable pageable) {
        return repository.findByNameContainingIgnoreCase(
                name.trim(), pageable).map(mapper::toResponse);
    }

    public Page<SchoolResponse> findByActive(boolean active, Pageable pageable) {
        return repository.findByActive(active, pageable).map(mapper::toResponse);
    }

    public Page<SchoolResponse> findByMinimumStudents(int minimum, Pageable pageable) {
        return repository.findActiveSchoolsByMinimumStudents(
                minimum, pageable).map(mapper::toResponse);
    }

    @Transactional
    public SchoolResponse update(UUID id, SchoolUpdateRequest request) {
        log.info("Updating school: {}", id);
        School school = findSchoolOrThrow(id);

        school.update(request.name(), request.studentCount());

        repository.flush();
        return mapper.toResponse(school);
    }

    @Transactional
   public SchoolResponse activate(UUID id) {
        log.info("Activating school: {}", id);
        School school = findSchoolOrThrow(id);
        school.activate();
        repository.flush();

        return mapper.toResponse(school);
    }

    @Transactional
    public SchoolResponse deactivate(UUID id) {
        log.info("Deactivating school: {}", id);
        School school = findSchoolOrThrow(id);
        school.deactivate();
        repository.flush();

        return mapper.toResponse(school);
    }

    public SchoolStatisticsResponse getStatistics() {

        long totalSchools = repository.count();
        long activeSchools = repository.countByActive(true);
        long inactiveSchools = repository.countByActive(false);

        long totalActiveStudents = repository.countTotalActiveStudentsNative();

        return new SchoolStatisticsResponse(
                totalSchools,
                activeSchools,
                inactiveSchools,
                totalActiveStudents
        );
    }

    private School findSchoolOrThrow(UUID id) {

        return repository.findById(id).orElseThrow(() -> {
            log.warn("School not found: {}", id);

            return new SchoolNotFoundException(id.toString());
        });
    }
}
