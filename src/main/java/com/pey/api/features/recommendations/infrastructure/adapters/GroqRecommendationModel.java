package com.pey.api.features.recommendations.infrastructure.adapters;

import com.pey.api.features.recommendations.domain.entities.Candidate;
import com.pey.api.features.recommendations.domain.entities.ModelChoice;
import com.pey.api.features.recommendations.domain.gateways.RecommendationModel;
import com.pey.api.features.recommendations.infrastructure.properties.GroqProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public class GroqRecommendationModel implements RecommendationModel {
    private static final BigDecimal TEMPERATURE = new BigDecimal("0.3");
    private static final int MAX_COMPLETION_TOKENS = 1024;

    private final RestClient restClient;
    private final GroqProperties properties;
    private final GroqPrompt prompt;
    private final ObjectMapper objectMapper;

    @Override
    public Optional<ModelChoice> choose(List<Candidate> candidates, int hour, String question) {
        if (!properties.hasApiKey()) {
            return Optional.empty();
        }
        try {
            GroqChatResponse response = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request(candidates, hour, question))
                    .retrieve()
                    .body(GroqChatResponse.class);
            return content(response).flatMap(this::parse);
        } catch (RuntimeException e) {
            log.warn("Groq no respondió, se recomienda por ventas: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private GroqChatRequest request(List<Candidate> candidates, int hour, String question) {
        return new GroqChatRequest(
                properties.model(),
                List.of(
                        new GroqMessage("system", GroqPrompt.SYSTEM),
                        new GroqMessage("user", prompt.userMessage(candidates, hour, question))
                ),
                TEMPERATURE,
                MAX_COMPLETION_TOKENS,
                new GroqResponseFormat("json_object"),
                properties.reasoningEffortOrNull(),
                false
        );
    }

    private Optional<String> content(GroqChatResponse response) {
        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            return Optional.empty();
        }
        GroqMessage message = response.choices().getFirst().message();
        return message == null ? Optional.empty() : Optional.ofNullable(message.content());
    }

    private Optional<ModelChoice> parse(String content) {
        JsonNode json = objectMapper.readTree(content);
        int laneNumber = json.path("laneNumber").asInt(-1);
        JsonNode message = json.path("message");
        if (laneNumber < 1 || !message.isValueNode() || message.isNull()) {
            log.warn("Groq respondió con un formato inesperado: {}", content);
            return Optional.empty();
        }
        return Optional.of(new ModelChoice(laneNumber, message.asText()));
    }
}
