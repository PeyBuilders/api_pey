package com.pey.api.features.machines.infrastructure.routes;

import com.pey.api.core.security.PublicRoutes;
import com.pey.api.features.machines.infrastructure.controllers.DeviceController;
import com.pey.api.features.machines.infrastructure.controllers.MachineController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class MachineRoutes {
    public static final String DEVICE_BASE = "/api/device";

    @Bean
    public RouterFunction<ServerResponse> machineRouter(MachineController controller) {
        return route()
                .path("/api/machines", r -> r
                        .POST("", controller::create)
                        .GET("", controller::getMine)
                        .GET("/{id}", controller::getById)
                        .PUT("/{id}", controller::update)
                        .POST("/{id}/activate", controller::activate)
                        .POST("/{id}/deactivate", controller::deactivate)
                        .POST("/{id}/rotate-key", controller::rotateKey)
                        .GET("/{id}/events", controller::events))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> deviceRouter(DeviceController controller) {
        return route()
                .path(DEVICE_BASE, r -> r
                        .POST("/heartbeat", controller::heartbeat)
                        .POST("/events", controller::reportEvent)
                        .GET("/sales/active", controller::getActiveSale)
                        .POST("/sales/confirm-delivery", controller::confirmSaleDelivery))
                .build();
    }

    @Bean
    public PublicRoutes devicePublicRoutes() {
        return PublicRoutes.of(DEVICE_BASE + "/**");
    }
}
