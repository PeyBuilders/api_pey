package com.pey.api.features.peoples.infrastructure.routes;

import com.pey.api.features.peoples.infrastructure.controllers.PersonController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class PersonRoutes {

    @Bean
    public RouterFunction<ServerResponse> personRouter(PersonController controller) {
        return route()
                .path("/api/peoples", r -> r
                        .GET("/me", controller::getMe)
                        .PUT("/me", controller::updateMe)
                        .DELETE("/me", controller::deleteMe))
                .build();
    }
}
