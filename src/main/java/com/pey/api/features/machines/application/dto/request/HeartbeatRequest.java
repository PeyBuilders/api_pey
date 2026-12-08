package com.pey.api.features.machines.application.dto.request;

import jakarta.validation.constraints.Size;

public record HeartbeatRequest(
        @Size(max = 30, message = "La versión de firmware no puede exceder 30 caracteres")
        String firmwareVersion
) {
}
