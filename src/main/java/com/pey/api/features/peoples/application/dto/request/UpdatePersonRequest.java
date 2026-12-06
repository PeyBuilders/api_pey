package com.pey.api.features.peoples.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdatePersonRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        String name,

        @Size(max = 100, message = "El segundo nombre no puede exceder 100 caracteres")
        String secondName,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 100, message = "El apellido no puede exceder 100 caracteres")
        String lastName,

        @Size(max = 100, message = "El segundo apellido no puede exceder 100 caracteres")
        String secondLastName
) {
}
