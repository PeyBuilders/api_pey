package com.pey.api.features.notifications.infrastructure.adapters;

import com.pey.api.features.notifications.domain.entities.NotificationSettings;
import com.pey.api.features.notifications.domain.repositories.NotificationSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Optional;

@RequiredArgsConstructor
public class MySQLNotificationSettingsRepository implements NotificationSettingsRepository {

    private static final String FIND = "SELECT user_id, notify_email, telegram_chat_id "
            + "FROM user_notification_settings WHERE user_id = ?";

    private static final String UPSERT = "INSERT INTO user_notification_settings "
            + "(user_id, notify_email, telegram_chat_id) VALUES (?, ?, ?) AS incoming "
            + "ON DUPLICATE KEY UPDATE notify_email = incoming.notify_email, "
            + "telegram_chat_id = incoming.telegram_chat_id";

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Optional<NotificationSettings> findByUserId(Long userId) {
        return jdbcTemplate.query(FIND, (rs, row) -> NotificationSettings.builder()
                .userId(rs.getLong("user_id"))
                .notifyEmail(rs.getBoolean("notify_email"))
                .telegramChatId(rs.getString("telegram_chat_id"))
                .build(), userId).stream().findFirst();
    }

    @Override
    public void save(NotificationSettings settings) {
        jdbcTemplate.update(UPSERT, settings.getUserId(), settings.isNotifyEmail(), settings.getTelegramChatId());
    }
}
