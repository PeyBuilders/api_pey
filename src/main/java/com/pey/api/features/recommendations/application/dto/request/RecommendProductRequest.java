package com.pey.api.features.recommendations.application.dto.request;

import jakarta.validation.constraints.Size;

public record RecommendProductRequest(
        @Size(max = 200, message = "La pregunta no puede pasar de 200 caracteres")
        String question
) {
}
