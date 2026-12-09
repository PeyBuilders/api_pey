package com.pey.api.features.notifications.infrastructure.controllers;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.notifications.application.dto.request.UpdateNotificationSettingsRequest;
import com.pey.api.features.notifications.application.usecases.GetMyNotificationSettings;
import com.pey.api.features.notifications.application.usecases.SendTestNotification;
import com.pey.api.features.notifications.application.usecases.UpdateMyNotificationSettings;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@RequiredArgsConstructor
public class NotificationController {

    private final GetMyNotificationSettings getMyNotificationSettings;
    private final UpdateMyNotificationSettings updateMyNotificationSettings;
    private final SendTestNotification sendTestNotification;
    private final RequestReader reader;

    public ServerResponse getSettings(ServerRequest request) {
        return ServerResponse.ok().body(getMyNotificationSettings.execute(reader.userId(request)));
    }

    public ServerResponse updateSettings(ServerRequest request) throws Exception {
        UpdateNotificationSettingsRequest body = reader.body(request, UpdateNotificationSettingsRequest.class);
        return ServerResponse.ok().body(updateMyNotificationSettings.execute(reader.userId(request), body));
    }

    public ServerResponse sendTest(ServerRequest request) {
        return ServerResponse.ok().body(sendTestNotification.execute(reader.userId(request)));
    }
}
