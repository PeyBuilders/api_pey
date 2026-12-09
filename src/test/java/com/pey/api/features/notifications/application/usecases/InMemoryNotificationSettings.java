package com.pey.api.features.notifications.application.usecases;

import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.repositories.NotificationSettingsRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryNotificationSettings implements NotificationSettingsRepository {

    private final Map<Long, NotificationSettings> settings = new HashMap<>();

    @Override
    public Optional<NotificationSettings> findByUserId(Long userId) {
        return Optional.ofNullable(settings.get(userId));
    }

    @Override
    public void save(NotificationSettings value) {
        settings.put(value.getUserId(), value);
    }
}
