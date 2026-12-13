package com.edufulldev.schoolmealmanager.school.exception;

import com.edufulldev.schoolmealmanager.shared.exception.BusinessException;

public class DuplicateSchoolCodeException extends BusinessException {
    public DuplicateSchoolCodeException(String code) {

        super("School code already exists: " + code);
    }
}
