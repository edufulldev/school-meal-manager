package com.edufulldev.schoolmealmanager.school.repository;

import com.edufulldev.schoolmealmanager.school.domain.School;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SchoolRepository extends JpaRepository<School, UUID> {

    Optional<School> findByCode(String code);
    boolean existsByCode(String code);
    Page<School> findByActive(boolean active, Pageable pageable);
    Page<School> findByNameContainingIgnoreCase(String name, Pageable pageable);
    long countByActive(boolean active);

    @Query("""
            SELECT s
            FROM School s
            WHERE s.active = true
            AND s.studentCount >= :minimum
            """)
    Page<School> findActiveSchoolsByMinimumStudents(
            @Param("minimum") int minimum,
            Pageable pageable
    );
    @Query("""
            SELECT COALESCE(SUM(s.studentCount), 0)
            FROM School s
            WHERE s.active = true
            """)
    long countTotalActiveStudents();

    @Query(value = """
            SELECT ISNULL(
                SUM(CAST(student_count AS BIGINT)), 0
            )
            FROM school_meal.schools
            WHERE active = 1
            """, nativeQuery = true)
    long countTotalActiveStudentsNative();
}
