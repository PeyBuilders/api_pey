package com.pey.api.features.notifications.application.usecases;

import com.pey.api.features.notifications.domain.entities.Alert;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.gateways.AlertSender;
import com.pey.api.features.notifications.domain.repositories.AlertSourceRepository;
import com.pey.api.features.notifications.domain.repositories.NotificationSettingsRepository;
import com.pey.api.features.notifications.domain.services.AlertTracker;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class CheckAlerts {

    private final AlertSourceRepository sourceRepository;
    private final NotificationSettingsRepository settingsRepository;
    private final AlertTracker tracker;
    private final AlertSender sender;

    public int execute() {
        List<Alert> alerts = tracker.detect(sourceRepository.findLaneSnapshots(),
                sourceRepository.findPendingRefunds());
        for (Alert alert : alerts) {
            NotificationSettings settings = settingsRepository.findByUserId(alert.getUserId())
                    .orElseGet(() -> NotificationSettings.empty(alert.getUserId()));
            sender.send(alert, settings);
        }
        return alerts.size();
    }
}
