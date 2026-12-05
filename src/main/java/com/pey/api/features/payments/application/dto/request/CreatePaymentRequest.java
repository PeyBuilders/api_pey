package com.pey.api.features.payments.application.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreatePaymentRequest(
        @NotNull(message = "La wallet de origen es obligatoria")
        Long fromWalletId,

        @NotNull(message = "La wallet de destino es obligatoria")
        Long toWalletId,

        @NotNull(message = "El monto es obligatorio")
        @Positive(message = "El monto debe ser mayor a 0")
        @Digits(integer = 17, fraction = 2, message = "Máximo 2 decimales")
        BigDecimal amount,

        @Size(max = 255, message = "El concepto no puede exceder 255 caracteres")
        String concept
) {
}
