package com.pey.api.features.refunds.infrastructure.routes;

import com.pey.api.features.refunds.infrastructure.controllers.RefundController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class RefundRoutes {

    @Bean
    public RouterFunction<ServerResponse> refundRouter(RefundController controller) {
        return route()
                .path("/api/refunds", r -> r
                        .GET("", controller::getMine)
                        .POST("/{paymentId}", controller::register))
                .build();
    }
}
