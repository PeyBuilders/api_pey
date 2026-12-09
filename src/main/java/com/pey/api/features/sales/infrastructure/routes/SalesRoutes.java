package com.pey.api.features.sales.infrastructure.routes;

import com.pey.api.core.security.PublicRoutes;
import com.pey.api.features.sales.infrastructure.controllers.SalesDeviceController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class SalesRoutes {
    @Bean
    public RouterFunction<ServerResponse> salesDeviceRouter(SalesDeviceController controller) {
        return route()
                .POST("/api/device/sales", controller::start)
                .build();
    }

    @Bean
    public PublicRoutes salesPublicRoutes() {
        return PublicRoutes.of("/api/device/sales");
    }
}
