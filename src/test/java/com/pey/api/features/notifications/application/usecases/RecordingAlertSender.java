package com.pey.api.features.notifications.application.usecases;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.Delivery;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.gateways.AlertSender;

import java.util.ArrayList;
import java.util.List;

public class RecordingAlertSender implements AlertSender {

    private final List<Alert> sent = new ArrayList<>();
    private Delivery result = Delivery.DELIVERED;

    public void willReturn(Delivery result) {
        this.result = result;
    }

    public List<Alert> sent() {
        return sent;
    }

    @Override
    public Delivery send(Alert alert, NotificationSettings settings) {
        sent.add(alert);
        return result;
    }
}
