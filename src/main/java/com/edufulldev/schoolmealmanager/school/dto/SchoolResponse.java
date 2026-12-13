package com.edufulldev.schoolmealmanager.school.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record SchoolResponse(

        UUID id,
        String name,
        String code,
        int studentCount,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
