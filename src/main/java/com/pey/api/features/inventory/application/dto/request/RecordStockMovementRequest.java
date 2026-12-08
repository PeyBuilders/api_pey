package com.pey.api.features.inventory.application.dto.request;

import com.pey.api.features.inventory.domain.entities.MovementType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RecordStockMovementRequest(
        @NotNull(message = "El tipo es obligatorio (RESTOCK, WASTE o ADJUSTMENT)")
        MovementType type,

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = -100, message = "La cantidad debe estar entre -100 y 100")
        @Max(value = 100, message = "La cantidad debe estar entre -100 y 100")
        Integer quantity,

        @Size(max = 160, message = "El motivo no puede exceder 160 caracteres")
        String reason
) {
}
