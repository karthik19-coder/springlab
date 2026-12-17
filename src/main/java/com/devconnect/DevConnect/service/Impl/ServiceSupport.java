package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.exception.BadRequestException;

/**
 * Shared string validation and normalization helpers used across service implementations.
 */
final class ServiceSupport {

    private ServiceSupport() {}

    static String requireNonBlank(String value, String fieldLabel) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(fieldLabel + " cannot be null or blank");
        }
        return value.trim();
    }

    static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

