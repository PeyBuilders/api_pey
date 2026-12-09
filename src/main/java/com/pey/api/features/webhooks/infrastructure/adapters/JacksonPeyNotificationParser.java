package com.pey.api.features.webhooks.infrastructure.adapters;

import com.pey.api.features.webhooks.application.dto.request.PeyWebhookRequest;
import com.pey.api.features.webhooks.application.services.PeyNotificationParser;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;

@RequiredArgsConstructor
public class JacksonPeyNotificationParser implements PeyNotificationParser {
    private final ObjectMapper objectMapper;
    private final Clock clock;

    @Override
    public PeyWebhookRequest parse(String rawBody) {
        try {
            JsonNode root = objectMapper.readTree(rawBody);
            JsonNode data = root == null ? null : root.path("data");
            if (data == null || data.isMissingNode() || data.isNull()) {
                return null;
            }
            return new PeyWebhookRequest(
                    text(root, "type"),
                    text(data, "transactionId"),
                    text(data, "codiQrId"),
                    parsePaidAt(data.get("datePaid")),
                    text(data.path("metadata"), "trackingKey")
            );
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private LocalDateTime parsePaidAt(JsonNode value) {
        if (value == null || value.isNull()) {
            return null;
        }
        try {
            if (value.isNumber()) {
                return toLocal(Instant.ofEpochSecond(value.asLong()));
            }
            String raw = value.asText();
            try {
                return toLocal(Instant.ofEpochSecond(Long.parseLong(raw)));
            } catch (NumberFormatException ignored) {
                return toLocal(Instant.parse(raw));
            }
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private LocalDateTime toLocal(Instant instant) {
        return LocalDateTime.ofInstant(instant, clock.getZone());
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node == null ? null : node.get(field);
        return value == null || value.isNull() ? null : value.asText();
    }
}
