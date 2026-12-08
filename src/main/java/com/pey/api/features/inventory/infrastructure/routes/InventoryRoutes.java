package com.pey.api.features.inventory.infrastructure.routes;

import com.pey.api.features.inventory.infrastructure.controllers.InventoryController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class InventoryRoutes {

    @Bean
    public RouterFunction<ServerResponse> inventoryRouter(InventoryController controller) {
        return route()
                .path("/api/machines/{machineId}", r -> r
                        .GET("/stock", controller::stock)
                        .POST("/lanes/{laneId}/movements", controller::recordMovement)
                        .GET("/lanes/{laneId}/movements", controller::movements))
                .build();
    }
}
