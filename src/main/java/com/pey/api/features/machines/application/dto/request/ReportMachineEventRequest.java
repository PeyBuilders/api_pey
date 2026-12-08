package com.pey.api.features.machines.application.dto.request;

import com.pey.api.features.machines.domain.entities.MachineEventType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReportMachineEventRequest(
        @NotNull(message = "El tipo es obligatorio (BOOT, ONLINE, OFFLINE, WIFI_RECONNECT, SERVO_ERROR, SENSOR_ERROR u OTHER)")
        MachineEventType type,

        @Size(max = 255, message = "El mensaje no puede exceder 255 caracteres")
        String message
) {
}
