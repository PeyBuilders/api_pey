package com.pey.api.features.notifications.application.usecases;

import com.pey.api.features.notifications.application.dto.response.TestNotificationResponse;
import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.gateways.AlertSender;
import com.pey.api.features.notifications.domain.repositories.NotificationSettingsRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SendTestNotification {

    private final NotificationSettingsRepository settingsRepository;
    private final AlertSender sender;

    public TestNotificationResponse execute(Long userId) {
        NotificationSettings settings = settingsRepository.findByUserId(userId)
                .orElseGet(() -> NotificationSettings.empty(userId));
        return TestNotificationResponse.of(sender.send(Alert.test(userId), settings));
    }
}
