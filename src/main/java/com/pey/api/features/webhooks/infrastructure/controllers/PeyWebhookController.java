package com.pey.api.features.webhooks.infrastructure.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pey.api.features.webhooks.application.dto.request.PeyWebhookRequest;
import com.pey.api.features.webhooks.application.usecases.ProcessPeyWebhook;
import com.pey.api.features.webhooks.application.usecases.ReceivePeyWebhook;
import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@RequiredArgsConstructor
public class PeyWebhookController {
    private final ReceivePeyWebhook receivePeyWebhook;
    private final ProcessPeyWebhook processPeyWebhook;
    private final ObjectMapper objectMapper;
    private final TaskExecutor taskExecutor;

    public ServerResponse receive(ServerRequest request) throws Exception {
        String rawBody = request.body(String.class);
        String eventId = request.headers().firstHeader("webhook-id");
        PeyWebhookRequest notification = parseBody(rawBody);

        receivePeyWebhook.execute(
                eventId,
                request.headers().firstHeader("webhook-timestamp"),
                request.headers().firstHeader("webhook-signature"),
                rawBody
        );
        taskExecutor.execute(() -> processPeyWebhook.execute(eventId, notification));
        return ServerResponse.status(HttpStatus.ACCEPTED).build();
    }

    private PeyWebhookRequest parseBody(String rawBody) {
        try {
            JsonNode root = objectMapper.readTree(rawBody);
            JsonNode data = root == null ? null : root.path("data");
            return parseNotification(root, data);
        } catch (Exception ignored) {
            return null;
        }
    }

    private PeyWebhookRequest parseNotification(JsonNode root, JsonNode data) {
        if (root == null || data == null || data.isMissingNode() || data.isNull()) {
            return null;
        }
        String type = text(root, "type");
        String transactionId = text(data, "transactionId");
        String codiQrId = text(data, "codiQrId");
        String trackingKey = text(data.path("metadata"), "trackingKey");
        LocalDateTime paidAt = parsePaidAt(data.get("datePaid"));
        return new PeyWebhookRequest(type, transactionId, codiQrId, paidAt, trackingKey);
    }

    private LocalDateTime parsePaidAt(JsonNode value) {
        if (value == null || value.isNull()) {
            return null;
        }
        try {
            if (value.isNumber()) {
                return LocalDateTime.ofInstant(Instant.ofEpochSecond(value.asLong()), ZoneOffset.UTC);
            }
            String raw = value.asText();
            try {
                return LocalDateTime.ofInstant(Instant.ofEpochSecond(Long.parseLong(raw)), ZoneOffset.UTC);
            } catch (NumberFormatException ignored) {
                return LocalDateTime.ofInstant(Instant.parse(raw), ZoneOffset.UTC);
            }
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node == null ? null : node.get(field);
        return value == null || value.isNull() ? null : value.asText();
    }
}
