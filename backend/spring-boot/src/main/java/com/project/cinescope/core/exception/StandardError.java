package com.project.cinescope.core.exception;

import java.time.Instant;

public record StandardError(
        Instant timestamp,
        Integer status,
        String message,
        String path
) {
}
