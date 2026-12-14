package com.pey.api.features.recommendations.infrastructure.routes;

import com.pey.api.features.recommendations.infrastructure.controllers.RecommendationController;
import com.pey.api.features.recommendations.infrastructure.controllers.RecommendationDeviceController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class RecommendationRoutes {
    @Bean
    public RouterFunction<ServerResponse> recommendationDeviceRouter(RecommendationDeviceController controller) {
        return route()
                .POST("/api/device/recommendations", controller::recommend)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> recommendationRouter(RecommendationController controller) {
        return route()
                .POST("/api/machines/{machineId}/recommendations", controller::recommend)
                .build();
    }
}
