package com.pey.api.features.recommendations.infrastructure.adapters;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

public record GroqChatRequest(
        String model,
        List<GroqMessage> messages,
        BigDecimal temperature,
        @JsonProperty("max_tokens") int maxTokens,
        @JsonProperty("response_format") GroqResponseFormat responseFormat
) {
}
