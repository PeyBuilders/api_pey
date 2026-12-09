package com.pey.api.features.notifications.domain;

import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotificationSettingsTest {

    @Test
    void guardaElChatDeTelegram() {
        NotificationSettings settings = NotificationSettings.empty(1L);
        settings.configure(false, " 123456789 ");
        assertTrue(settings.hasTelegram());
        assertEquals("123456789", settings.getTelegramChatId());
    }

    @Test
    void unChatVacioDesactivaTelegram() {
        NotificationSettings settings = NotificationSettings.empty(1L);
        settings.configure(true, "  ");
        assertFalse(settings.hasTelegram());
        assertTrue(settings.isNotifyEmail());
    }
}
