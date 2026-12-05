package com.pey.api.features.auth.infrastructure.routes;

import com.pey.api.core.security.PublicRoutes;
import com.pey.api.features.auth.infrastructure.controllers.AuthController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class AuthRoutes {

    public static final String BASE = "/api/auth";
    private static final String REGISTER = "/register";
    private static final String LOGIN = "/login";
    private static final String REFRESH = "/refresh";
    private static final String LOGOUT = "/logout";
    private static final String ME = "/me";

    @Bean
    public RouterFunction<ServerResponse> authRouter(AuthController controller) {
        return route()
                .path(BASE, r -> r
                        .POST(REGISTER, controller::register)
                        .POST(LOGIN, controller::login)
                        .POST(REFRESH, controller::refresh)
                        .POST(LOGOUT, controller::logout)
                        .GET(ME, controller::me))
                .build();
    }

    @Bean
    public PublicRoutes authPublicRoutes() {
        return PublicRoutes.of(BASE + REGISTER, BASE + LOGIN, BASE + REFRESH, BASE + LOGOUT);
    }
}
