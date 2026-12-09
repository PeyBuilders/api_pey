package com.pey.api.features.machines.application.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ConfirmMachineSaleRequest(
        @NotNull(message = "El ID de la venta es obligatorio")
        @Positive(message = "El ID de la venta debe ser positivo")
        Long saleId,
        @NotNull(message = "El resultado del sensor es obligatorio")
        Boolean delivered
) {
}
