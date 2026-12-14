package com.pey.api.features.machines.infrastructure.routes;

import com.pey.api.core.exception.BusinessException;
import com.pey.api.core.exception.ValidationException;
import com.pey.api.core.web.DeviceError;
import com.pey.api.core.web.DeviceErrorFilter;
import com.pey.api.features.machines.domain.exceptions.InvalidMachineKeyException;
import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;
import com.pey.api.features.machines.domain.exceptions.MachineSaleNotFoundException;
import com.pey.api.features.machines.domain.exceptions.MachineSaleNotPaidException;
import com.pey.api.features.machines.domain.exceptions.MachineSaleResultConflictException;
import com.pey.api.features.machines.infrastructure.controllers.DeviceDeliveryController;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.Map;
import com.pey.api.core.security.PublicRoutes;
import com.pey.api.features.machines.infrastructure.controllers.DeviceController;
import com.pey.api.features.machines.infrastructure.controllers.MachineController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class MachineRoutes {
    public static final String DEVICE_BASE = "/api/device";
    public static final String CONTRACT_BASE = "/api/maquinas";

    @Bean
    public RouterFunction<ServerResponse> machineRouter(MachineController controller) {
        return route()
                .path("/api/machines", r -> r
                        .POST("", controller::create)
                        .GET("", controller::getMine)
                        .GET("/{id}", controller::getById)
                        .PUT("/{id}", controller::update)
                        .POST("/{id}/activate", controller::activate)
                        .POST("/{id}/deactivate", controller::deactivate)
                        .POST("/{id}/rotate-key", controller::rotateKey)
                        .GET("/{id}/events", controller::events))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> deviceRouter(DeviceController controller) {
        return route()
                .path(DEVICE_BASE, r -> r
                        .POST("/heartbeat", controller::heartbeat)
                        .POST("/events", controller::reportEvent)
                        .GET("/sales/active", controller::getActiveSale)
                        .POST("/sales/confirm-delivery", controller::confirmSaleDelivery))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> deviceDeliveryRouter(DeviceDeliveryController controller) {
        return route()
                .POST(CONTRACT_BASE + "/{id}/ventas/{ventaId}/entrega", controller::report)
                .filter(new DeviceErrorFilter(Map.of(
                        InvalidMachineKeyException.class,
                        new DeviceError(401, "clave_invalida", "Clave de máquina inválida"),
                        MachineNotFoundException.class,
                        new DeviceError(404, "maquina_no_encontrada", "Máquina no encontrada"),
                        MachineSaleNotFoundException.class,
                        new DeviceError(404, "venta_no_encontrada", "Venta no encontrada"),
                        MachineSaleNotPaidException.class,
                        new DeviceError(409, "no_pagada", "La venta no está pagada"),
                        MachineSaleResultConflictException.class,
                        new DeviceError(409, "entrega_distinta", "La venta ya se cerró con otro resultado"),
                        ValidationException.class,
                        new DeviceError(400, "resultado_invalido", "El resultado debe ser entregado o fallo"),
                        HttpMessageNotReadableException.class,
                        new DeviceError(400, "cuerpo_invalido", "El cuerpo de la petición no es válido"),
                        BusinessException.class,
                        new DeviceError(400, "cuerpo_invalido", "El cuerpo de la petición no es válido"))))
                .build();
    }

    @Bean
    public PublicRoutes devicePublicRoutes() {
        return PublicRoutes.of(DEVICE_BASE + "/**", CONTRACT_BASE + "/**");
    }
}
