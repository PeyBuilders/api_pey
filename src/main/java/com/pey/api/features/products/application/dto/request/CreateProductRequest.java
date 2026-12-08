package com.pey.api.features.products.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String name,

        @Size(max = 255, message = "La descripción no puede exceder 255 caracteres")
        String description,

        @Size(max = 255, message = "La URL de la imagen no puede exceder 255 caracteres")
        @Pattern(regexp = "^\\s*$|^https?://\\S+$", message = "La imagen debe ser una URL http o https")
        String imageUrl
) {
}
