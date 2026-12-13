
package com.edufulldev.schoolmealmanager.school.domain;

import com.edufulldev.schoolmealmanager.school.exception.InvalidSchoolException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Entity
@Table(name = "schools", schema = "school_meal")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150, columnDefinition = "NVARCHAR(150)")
    private String name;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "student_count", nullable = false)
    private int studentCount;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public School(String name, String code, int studentCount) {
        validateName(name);
        validateCode(code);
        validateStudentCount(studentCount);

        this.name = name.trim();
        this.code = code.trim();
        this.studentCount = studentCount;
        this.active = true;
    }

    public void update(String name, int studentCount) {
        validateName(name);
        validateStudentCount(studentCount);

        this.name = name.trim();
        this.studentCount = studentCount;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidSchoolException(
                    "School name is required"
            );
        }

        if (name.trim().length() > 150) {
            throw new InvalidSchoolException(
                    "School name must not exceed 150 characters"
            );
        }
    }

    private void validateCode(String code) {
        if (code == null || code.isBlank()) {
            throw new InvalidSchoolException(
                    "School code is required"
            );
        }

        if (code.trim().length() > 30) {
            throw new InvalidSchoolException(
                    "School code must not exceed 30 characters"
            );
        }
    }

    private void validateStudentCount(int studentCount) {
        if (studentCount < 0) {
            throw new InvalidSchoolException(
                    "Student count cannot be negative"
            );
        }
    }

    @PrePersist
    private void prePersist() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    private void preUpdate() {
        this.updatedAt = LocalDateTime.now(ZoneOffset.UTC);
    }
}
