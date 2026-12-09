package com.pey.api.features.notifications.application.dto.response;

import com.pey.api.features.notifications.domain.entities.NotificationSettings;

public record NotificationSettingsResponse(boolean notifyEmail, String telegramChatId) {
    public static NotificationSettingsResponse from(NotificationSettings settings) {
        return new NotificationSettingsResponse(settings.isNotifyEmail(), settings.getTelegramChatId());
    }
}
