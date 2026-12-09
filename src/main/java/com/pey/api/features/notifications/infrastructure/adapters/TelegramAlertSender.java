package com.pey.api.features.notifications.infrastructure.adapters;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.Delivery;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.gateways.AlertSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@RequiredArgsConstructor
public class TelegramAlertSender implements AlertSender {

    private static final int TOO_MANY_REQUESTS = 429;

    private final RestClient restClient;
    private final String botToken;
    private final AlertSender fallback;

    @Override
    public Delivery send(Alert alert, NotificationSettings settings) {
        if (!settings.hasTelegram()) {
            return fallback.send(alert, settings);
        }
        try {
            restClient.post()
                    .uri("/bot{token}/sendMessage", botToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new TelegramMessage(settings.getTelegramChatId(), alert.getText()))
                    .retrieve()
                    .toBodilessEntity();
            return Delivery.DELIVERED;
        } catch (RestClientResponseException e) {
            return handleRejection(alert, settings, e);
        } catch (RestClientException e) {
            log.warn("No se pudo contactar a Telegram para el usuario {}: {}. Se reintentará", alert.getUserId(),
                    e.getClass().getSimpleName());
            return Delivery.FAILED;
        }
    }

    private Delivery handleRejection(Alert alert, NotificationSettings settings, RestClientResponseException e) {
        HttpStatusCode status = e.getStatusCode();
        if (status.is5xxServerError() || status.value() == TOO_MANY_REQUESTS) {
            log.warn("Telegram no pudo procesar el aviso del usuario {}: {}. Se reintentará", alert.getUserId(),
                    status);
            return Delivery.FAILED;
        }
        log.warn("Telegram rechazó el aviso para el usuario {}: {}", alert.getUserId(), status);
        return fallback.send(alert, settings);
    }
}
