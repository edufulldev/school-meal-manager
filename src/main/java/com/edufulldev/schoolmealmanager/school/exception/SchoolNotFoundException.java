package com.edufulldev.schoolmealmanager.school.exception;

import com.edufulldev.schoolmealmanager.shared.exception.BusinessException;

public class SchoolNotFoundException extends BusinessException {

    public SchoolNotFoundException(String identifier) {
        super("School not found: " + identifier);
    }
}
