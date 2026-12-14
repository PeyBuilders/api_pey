package com.pey.api.features.recommendations.infrastructure.adapters;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record GroqChatRequest(
        String model,
        List<GroqMessage> messages,
        BigDecimal temperature,
        @JsonProperty("max_completion_tokens") int maxCompletionTokens,
        @JsonProperty("response_format") GroqResponseFormat responseFormat,
        @JsonProperty("reasoning_effort") String reasoningEffort,
        @JsonProperty("include_reasoning") Boolean includeReasoning
) {
}
