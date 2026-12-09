package com.pey.api.features.notifications.infrastructure.adapters;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.gateways.AlertSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@RequiredArgsConstructor
public class TelegramAlertSender implements AlertSender {

    private final RestClient restClient;
    private final String botToken;
    private final AlertSender fallback;

    @Override
    public boolean send(Alert alert, NotificationSettings settings) {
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
            return true;
        } catch (RestClientResponseException e) {
            log.warn("Telegram rechazó el aviso para el usuario {}: {}", alert.getUserId(), e.getStatusCode());
            return fallback.send(alert, settings);
        } catch (RestClientException e) {
            log.warn("No se pudo contactar a Telegram para el usuario {}: {}", alert.getUserId(),
                    e.getClass().getSimpleName());
            return fallback.send(alert, settings);
        }
    }
}
