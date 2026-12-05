package com.pey.api.features.users.infrastructure.routes;

import com.pey.api.features.users.infrastructure.controllers.UserController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class UserRoutes {

    @Bean
    public RouterFunction<ServerResponse> userRouter(UserController controller) {
        return route()
                .path("/api/users", r -> r
                        .PUT("/me", controller::updateMe)
                        .DELETE("/me", controller::deleteMe))
                .build();
    }
}
