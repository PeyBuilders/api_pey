package com.pey.api.features.dashboard.infrastructure.routes;

import com.pey.api.features.dashboard.infrastructure.controllers.DashboardController;
import com.pey.api.features.dashboard.infrastructure.controllers.MachineViewerController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class DashboardRoutes {

    @Bean
    public RouterFunction<ServerResponse> dashboardRouter(DashboardController controller) {
        return route()
                .path("/api/dashboard/machines", r -> r
                        .GET("", controller::machines)
                        .GET("/{machineId}/daily-sales", controller::dailySales)
                        .GET("/{machineId}/product-sales", controller::productSales)
                        .GET("/{machineId}/sales", controller::salesDetail)
                        .GET("/{machineId}/stock", controller::stock))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> machineViewerRouter(MachineViewerController controller) {
        return route()
                .path("/api/machines/{machineId}/viewers", r -> r
                        .GET("", controller::list)
                        .POST("", controller::add)
                        .DELETE("/{userId}", controller::remove))
                .build();
    }
}
