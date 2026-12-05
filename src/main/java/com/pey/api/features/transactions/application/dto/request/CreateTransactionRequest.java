package com.pey.api.features.transactions.application.dto.request;

import com.pey.api.features.transactions.domain.entities.TransactionType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateTransactionRequest(
        @NotNull(message = "La wallet es obligatoria")
        Long walletId,

        @NotNull(message = "El tipo es obligatorio (DEPOSIT o WITHDRAWAL)")
        TransactionType type,

        @NotNull(message = "El monto es obligatorio")
        @Positive(message = "El monto debe ser mayor a 0")
        @Digits(integer = 17, fraction = 2, message = "Máximo 2 decimales")
        BigDecimal amount,

        @Size(max = 255, message = "La descripción no puede exceder 255 caracteres")
        String description
) {
}
