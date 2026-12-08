package com.pey.api.features.products.infrastructure.routes;

import com.pey.api.features.products.infrastructure.controllers.ProductController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class ProductRoutes {

    @Bean
    public RouterFunction<ServerResponse> productRouter(ProductController controller) {
        return route()
                .path("/api/products", r -> r
                        .POST("", controller::create)
                        .GET("", controller::getMine)
                        .GET("/{id}", controller::getById)
                        .PUT("/{id}", controller::update)
                        .POST("/{id}/activate", controller::activate)
                        .POST("/{id}/deactivate", controller::deactivate)
                        .DELETE("/{id}", controller::delete))
                .build();
    }
}
