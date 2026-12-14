package com.pey.api.core.web;

import java.time.Instant;

public record DeviceErrorResponse(int status, String error, String message, Instant timestamp) {

    public static DeviceErrorResponse from(DeviceError error) {
        return new DeviceErrorResponse(error.status(), error.code(), error.message(), Instant.now());
    }
}
