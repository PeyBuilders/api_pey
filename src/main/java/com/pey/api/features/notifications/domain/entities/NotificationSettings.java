package com.pey.api.features.notifications.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotificationSettings {

    private Long userId;
    private boolean notifyEmail;
    private String telegramChatId;

    public static NotificationSettings empty(Long userId) {
        return NotificationSettings.builder().userId(userId).build();
    }

    public void configure(boolean notifyEmail, String telegramChatId) {
        this.notifyEmail = notifyEmail;
        this.telegramChatId = telegramChatId == null || telegramChatId.isBlank() ? null : telegramChatId.trim();
    }

    public boolean hasTelegram() {
        return telegramChatId != null;
    }
}
