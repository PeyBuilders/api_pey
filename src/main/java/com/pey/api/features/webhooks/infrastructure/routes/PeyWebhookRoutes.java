package com.pey.api.features.webhooks.infrastructure.routes;

import com.pey.api.core.security.PublicRoutes;
import com.pey.api.features.webhooks.infrastructure.controllers.PeyWebhookController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class PeyWebhookRoutes {
    @Bean
    public RouterFunction<ServerResponse> peyWebhookRouter(PeyWebhookController controller) {
        return route().POST("/api/webhooks/pey", controller::receive).build();
    }

    @Bean
    public PublicRoutes peyWebhookPublicRoutes() {
        return PublicRoutes.of("/api/webhooks/pey");
    }
}
