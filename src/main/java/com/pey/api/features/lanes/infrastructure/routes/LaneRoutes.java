package com.pey.api.features.lanes.infrastructure.routes;

import com.pey.api.features.lanes.infrastructure.controllers.LaneController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class LaneRoutes {

    @Bean
    public RouterFunction<ServerResponse> laneRouter(LaneController controller) {
        return route()
                .path("/api/machines/{machineId}/lanes", r -> r
                        .POST("", controller::create)
                        .GET("", controller::list)
                        .PUT("/{laneId}", controller::update)
                        .PUT("/{laneId}/product", controller::assignProduct)
                        .DELETE("/{laneId}/product", controller::clearProduct)
                        .POST("/{laneId}/enable", controller::enable)
                        .POST("/{laneId}/disable", controller::disable)
                        .DELETE("/{laneId}", controller::delete))
                .build();
    }
}
