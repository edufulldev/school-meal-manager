package com.edufulldev.schoolmealmanager.school.mapper;

import com.edufulldev.schoolmealmanager.school.domain.School;
import com.edufulldev.schoolmealmanager.school.dto.SchoolCreateRequest;
import com.edufulldev.schoolmealmanager.school.dto.SchoolResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SchoolMapper {

    SchoolResponse toResponse(School school);

    default School toEntity(SchoolCreateRequest request) {
        return new School(
                request.name(),
                request.code(),
                request.studentCount()
        );
    }
}
