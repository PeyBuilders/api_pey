package com.pey.api.features.lanes.application.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AssignLaneProductRequest(
        @NotNull(message = "El producto es obligatorio")
        Long productId,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        @Digits(integer = 10, fraction = 2, message = "Máximo 2 decimales")
        BigDecimal price
) {
}
