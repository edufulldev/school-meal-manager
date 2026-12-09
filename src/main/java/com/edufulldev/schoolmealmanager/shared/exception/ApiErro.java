package com.edufulldev.schoolmealmanager.shared.exception;

import java.time.Instant;
import java.util.Map;

public record ApiErro(

        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
