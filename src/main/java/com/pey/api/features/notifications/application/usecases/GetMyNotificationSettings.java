package com.pey.api.features.notifications.application.usecases;

import com.pey.api.features.notifications.application.dto.response.NotificationSettingsResponse;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.repositories.NotificationSettingsRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetMyNotificationSettings {

    private final NotificationSettingsRepository settingsRepository;

    public NotificationSettingsResponse execute(Long userId) {
        NotificationSettings settings = settingsRepository.findByUserId(userId)
                .orElseGet(() -> NotificationSettings.empty(userId));
        return NotificationSettingsResponse.from(settings);
    }
}
