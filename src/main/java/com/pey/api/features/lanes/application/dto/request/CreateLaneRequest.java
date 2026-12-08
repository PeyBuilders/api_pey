package com.pey.api.features.lanes.application.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateLaneRequest(
        @NotNull(message = "El número de carril es obligatorio")
        @Min(value = 1, message = "El número de carril debe estar entre 1 y 12")
        @Max(value = 12, message = "El número de carril debe estar entre 1 y 12")
        Integer laneNumber,

        @Min(value = 1, message = "La capacidad debe ser mayor a 0")
        @Max(value = 100, message = "La capacidad no puede exceder 100")
        Integer capacity,

        @Min(value = 0, message = "El umbral de aviso no puede ser negativo")
        Integer lowStockThreshold
) {
}
