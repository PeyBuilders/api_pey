package com.pey.api.features.transactions.infrastructure.routes;

import com.pey.api.features.transactions.infrastructure.controllers.TransactionController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class TransactionRoutes {

    @Bean
    public RouterFunction<ServerResponse> transactionRouter(TransactionController controller) {
        return route()
                .path("/api/transactions", r -> r
                        .POST("", controller::create)
                        .GET("/{id}", controller::getById)
                        .GET("/wallet/{walletId}", controller::getByWallet))
                .build();
    }
}
