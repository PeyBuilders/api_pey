package com.pey.api.features.notifications.infrastructure.adapters;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.Delivery;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.gateways.AlertSender;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LogAlertSender implements AlertSender {

    @Override
    public Delivery send(Alert alert, NotificationSettings settings) {
        log.info("[AVISO {}] usuario {}: {}", alert.getType(), alert.getUserId(), alert.getText());
        return Delivery.LOGGED;
    }
}
