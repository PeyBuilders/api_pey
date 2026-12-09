package com.pey.api.features.notifications.domain.repositories;

import com.pey.api.features.notifications.domain.entities.NotificationSettings;

import java.util.Optional;

public interface NotificationSettingsRepository {
    Optional<NotificationSettings> findByUserId(Long userId);

    void save(NotificationSettings settings);
}
