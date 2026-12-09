package com.pey.api.features.notifications.infrastructure.dependencies;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.notifications.application.usecases.CheckAlerts;
import com.pey.api.features.notifications.application.usecases.GetMyNotificationSettings;
import com.pey.api.features.notifications.application.usecases.SendTestNotification;
import com.pey.api.features.notifications.application.usecases.UpdateMyNotificationSettings;
import com.pey.api.features.notifications.domain.gateways.AlertSender;
import com.pey.api.features.notifications.domain.repositories.AlertSourceRepository;
import com.pey.api.features.notifications.domain.repositories.AlertStateRepository;
import com.pey.api.features.notifications.domain.repositories.NotificationSettingsRepository;
import com.pey.api.features.notifications.domain.services.AlertDetector;
import com.pey.api.features.notifications.infrastructure.adapters.LogAlertSender;
import com.pey.api.features.notifications.infrastructure.adapters.MySQLAlertSourceRepository;
import com.pey.api.features.notifications.infrastructure.adapters.MySQLAlertStateRepository;
import com.pey.api.features.notifications.infrastructure.adapters.MySQLNotificationSettingsRepository;
import com.pey.api.features.notifications.infrastructure.adapters.TelegramAlertSender;
import com.pey.api.features.notifications.infrastructure.controllers.NotificationController;
import com.pey.api.features.notifications.infrastructure.properties.TelegramProperties;
import com.pey.api.features.notifications.infrastructure.scheduling.AlertScheduler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Slf4j
@Configuration
@EnableConfigurationProperties(TelegramProperties.class)
public class NotificationDependencies {

    @Bean
    public AlertSourceRepository alertSourceRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLAlertSourceRepository(jdbcTemplate);
    }

    @Bean
    public AlertStateRepository alertStateRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLAlertStateRepository(jdbcTemplate);
    }

    @Bean
    public NotificationSettingsRepository notificationSettingsRepository(JdbcTemplate jdbcTemplate) {
        return new MySQLNotificationSettingsRepository(jdbcTemplate);
    }

    @Bean
    public AlertSender alertSender(TelegramProperties properties) {
        AlertSender logSender = new LogAlertSender();
        if (!properties.hasToken()) {
            log.info("TELEGRAM_BOT_TOKEN vacío: los avisos solo se escribirán en el log");
            return logSender;
        }
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        RestClient restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();
        return new TelegramAlertSender(restClient, properties.botToken(), logSender);
    }

    @Bean
    public AlertDetector alertDetector() {
        return new AlertDetector();
    }

    @Bean
    public CheckAlerts checkAlerts(AlertSourceRepository sourceRepository, AlertStateRepository stateRepository,
                                   NotificationSettingsRepository settingsRepository, AlertDetector detector,
                                   AlertSender sender) {
        return new CheckAlerts(sourceRepository, stateRepository, settingsRepository, detector, sender);
    }

    @Bean
    public ThreadPoolTaskScheduler alertTaskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);
        scheduler.setThreadNamePrefix("alerts-");
        return scheduler;
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    public AlertScheduler alertScheduler(ThreadPoolTaskScheduler alertTaskScheduler, CheckAlerts checkAlerts,
                                         @Value("${app.notifications.poll-interval:15000}") long pollIntervalMillis) {
        return new AlertScheduler(alertTaskScheduler, checkAlerts, Duration.ofMillis(pollIntervalMillis));
    }

    @Bean
    public GetMyNotificationSettings getMyNotificationSettings(NotificationSettingsRepository settingsRepository) {
        return new GetMyNotificationSettings(settingsRepository);
    }

    @Bean
    public UpdateMyNotificationSettings updateMyNotificationSettings(
            NotificationSettingsRepository settingsRepository) {
        return new UpdateMyNotificationSettings(settingsRepository);
    }

    @Bean
    public SendTestNotification sendTestNotification(NotificationSettingsRepository settingsRepository,
                                                     AlertSender sender) {
        return new SendTestNotification(settingsRepository, sender);
    }

    @Bean
    public NotificationController notificationController(GetMyNotificationSettings getMyNotificationSettings,
                                                         UpdateMyNotificationSettings updateMyNotificationSettings,
                                                         SendTestNotification sendTestNotification,
                                                         RequestReader reader) {
        return new NotificationController(getMyNotificationSettings, updateMyNotificationSettings,
                sendTestNotification, reader);
    }
}
