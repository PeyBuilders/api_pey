package com.pey.api.features.notifications.domain.gateways;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;

public interface AlertSender {
    boolean send(Alert alert, NotificationSettings settings);
}
