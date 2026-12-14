package com.pey.api.features.sales.application.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DeviceStartSaleRequest(
        @NotNull(message = "El número de carril es obligatorio")
        @Min(value = 1, message = "El número de carril debe ser mayor o igual a 1")
        @Max(value = 12, message = "El número de carril debe ser menor o igual a 12")
        Integer carril
) {
}
