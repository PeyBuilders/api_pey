package com.pey.api.features.charges.infrastructure.routes;

import com.pey.api.features.charges.infrastructure.controllers.ChargeController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class ChargeRoutes {

    @Bean
    public RouterFunction<ServerResponse> chargeRouter(ChargeController controller) {
        return route()
                .path("/api/charges", r -> r
                        .POST("/qr", controller::createQr))
                .build();
    }
}
