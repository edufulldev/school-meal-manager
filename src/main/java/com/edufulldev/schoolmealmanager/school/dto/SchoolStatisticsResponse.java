package com.edufulldev.schoolmealmanager.school.dto;

public record SchoolStatisticsResponse(

        long totalSchools,
        long activeSchools,
        long inactiveSchools,
        long totalActiveStudents
) {
}
