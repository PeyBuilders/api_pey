package com.pey.api.features.notifications.infrastructure.routes;

import com.pey.api.features.notifications.infrastructure.controllers.NotificationController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class NotificationRoutes {

    @Bean
    public RouterFunction<ServerResponse> notificationRouter(NotificationController controller) {
        return route()
                .path("/api/notifications", r -> r
                        .GET("/settings", controller::getSettings)
                        .PUT("/settings", controller::updateSettings)
                        .POST("/test", controller::sendTest))
                .build();
    }
}
