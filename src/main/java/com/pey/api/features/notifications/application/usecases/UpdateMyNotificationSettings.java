package com.pey.api.features.notifications.application.usecases;

import com.pey.api.features.notifications.application.dto.request.UpdateNotificationSettingsRequest;
import com.pey.api.features.notifications.application.dto.response.NotificationSettingsResponse;
import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.repositories.NotificationSettingsRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateMyNotificationSettings {

    private final NotificationSettingsRepository settingsRepository;

    public NotificationSettingsResponse execute(Long userId, UpdateNotificationSettingsRequest request) {
        NotificationSettings settings = settingsRepository.findByUserId(userId)
                .orElseGet(() -> NotificationSettings.empty(userId));
        settings.configure(Boolean.TRUE.equals(request.notifyEmail()), request.telegramChatId());
        settingsRepository.save(settings);
        return NotificationSettingsResponse.from(settings);
    }
}
