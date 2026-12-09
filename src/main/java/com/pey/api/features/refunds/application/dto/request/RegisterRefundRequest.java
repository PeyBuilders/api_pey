package com.pey.api.features.refunds.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRefundRequest(
        @NotBlank(message = "La clave de rastreo SPEI es obligatoria")
        @Size(max = 100, message = "La referencia no puede exceder 100 caracteres")
        String reference
) {
}
