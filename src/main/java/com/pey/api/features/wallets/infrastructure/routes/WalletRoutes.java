package com.pey.api.features.wallets.infrastructure.routes;

import com.pey.api.features.wallets.infrastructure.controllers.WalletController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class WalletRoutes {

    @Bean
    public RouterFunction<ServerResponse> walletRouter(WalletController controller) {
        return route()
                .path("/api/wallets", r -> r
                        .POST("", controller::create)
                        .GET("", controller::getMine)
                        .GET("/{id}", controller::getById))
                .build();
    }
}
