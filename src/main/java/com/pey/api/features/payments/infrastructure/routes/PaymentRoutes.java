package com.pey.api.features.payments.infrastructure.routes;

import com.pey.api.features.payments.infrastructure.controllers.PaymentController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class PaymentRoutes {

    @Bean
    public RouterFunction<ServerResponse> paymentRouter(PaymentController controller) {
        return route()
                .path("/api/payments", r -> r
                        .POST("", controller::create)
                        .GET("/{id}", controller::getById)
                        .GET("/wallet/{walletId}", controller::getByWallet)
                        .POST("/{id}/refund", controller::refund))
                .build();
    }
}
