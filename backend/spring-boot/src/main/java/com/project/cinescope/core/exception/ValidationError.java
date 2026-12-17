package com.project.cinescope.core.exception;

import java.time.Instant;
import java.util.Map;

public record ValidationError(
        Instant timestamp,
        Integer status,
        String message,
        Map<String, String> errors,
        String path
) {
}
