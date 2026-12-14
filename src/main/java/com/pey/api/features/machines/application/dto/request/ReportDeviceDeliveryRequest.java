package com.pey.api.features.machines.application.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ReportDeviceDeliveryRequest(
        @NotNull(message = "El resultado es obligatorio")
        @Pattern(regexp = "entregado|fallo", message = "El resultado debe ser entregado o fallo")
        String resultado
) {

    public boolean delivered() {
        return "entregado".equals(resultado);
    }
}
