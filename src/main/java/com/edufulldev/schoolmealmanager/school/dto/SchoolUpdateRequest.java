package com.edufulldev.schoolmealmanager.school.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record SchoolUpdateRequest(

        @NotBlank(message = "School name is required")
        @Size(max = 150)
        String name,

        @NotNull(message = "Student count is required")
        @PositiveOrZero(message = "Student count cannot be negative")
        Integer studentCount
) {
}
