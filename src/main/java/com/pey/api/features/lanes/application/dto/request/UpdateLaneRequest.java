package com.pey.api.features.lanes.application.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateLaneRequest(
        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad debe ser mayor a 0")
        @Max(value = 100, message = "La capacidad no puede exceder 100")
        Integer capacity,

        @NotNull(message = "El umbral de aviso es obligatorio")
        @Min(value = 0, message = "El umbral de aviso no puede ser negativo")
        Integer lowStockThreshold
) {
}
