package com.pey.api.features.sales.infrastructure.routes;

import com.pey.api.features.sales.domain.exceptions.MachineSaleNotFoundException;
import com.pey.api.features.sales.domain.exceptions.MachineSaleNotPaidException;
import com.pey.api.features.sales.domain.exceptions.MachineSaleResultConflictException;
import com.pey.api.features.sales.infrastructure.controllers.DeviceDeliveryController;
import com.pey.api.features.sales.infrastructure.controllers.MachineSaleDeviceController;
import com.pey.api.core.exception.BusinessException;
import com.pey.api.core.exception.ValidationException;
import com.pey.api.core.web.DeviceError;
import com.pey.api.core.web.DeviceErrorFilter;
import com.pey.api.features.charges.domain.exceptions.PaymentProviderException;
import com.pey.api.features.lanes.domain.exceptions.LaneNotFoundException;
import com.pey.api.features.machines.domain.exceptions.InvalidMachineKeyException;
import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;
import com.pey.api.features.sales.domain.exceptions.ActiveSaleException;
import com.pey.api.features.sales.domain.exceptions.SaleAlreadyPaidException;
import com.pey.api.features.sales.domain.exceptions.SaleNotFoundException;
import com.pey.api.features.sales.domain.exceptions.SaleUnavailableException;
import com.pey.api.features.sales.infrastructure.controllers.DeviceSaleController;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.Map;
import com.pey.api.features.sales.infrastructure.controllers.SalesDeviceController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.web.servlet.function.RouterFunctions.route;

@Configuration
public class SalesRoutes {

    private static final String CONTRACT_BASE = "/api/maquinas/{id}";
    @Bean
    public RouterFunction<ServerResponse> salesDeviceRouter(SalesDeviceController controller) {
        return route()
                .POST("/api/device/sales", controller::start)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> deviceSaleRouter(DeviceSaleController controller) {
        return route()
                .GET(CONTRACT_BASE + "/config", controller::config)
                .POST(CONTRACT_BASE + "/ventas", controller::start)
                .GET(CONTRACT_BASE + "/ventas/{ventaId}", controller::find)
                .POST(CONTRACT_BASE + "/ventas/{ventaId}/cancelar", controller::cancel)
                .filter(new DeviceErrorFilter(Map.ofEntries(
                        error(InvalidMachineKeyException.class, 401, "clave_invalida", "Clave de máquina inválida"),
                        error(MachineNotFoundException.class, 404, "maquina_no_encontrada", "Máquina no encontrada"),
                        error(SaleNotFoundException.class, 404, "venta_no_encontrada", "Venta no encontrada"),
                        error(LaneNotFoundException.class, 400, "carril_invalido", "Carril inválido"),
                        error(ValidationException.class, 400, "carril_invalido", "Carril inválido"),
                        error(SaleUnavailableException.class, 409, "sin_existencias", "El carril no tiene producto disponible"),
                        error(ActiveSaleException.class, 409, "venta_activa", "La máquina ya tiene una venta activa"),
                        error(SaleAlreadyPaidException.class, 409, "ya_pagada", "La venta ya está pagada"),
                        error(PaymentProviderException.class, 502, "pago_no_disponible", "No se pudo generar el cobro"),
                        error(HttpMessageNotReadableException.class, 400, "cuerpo_invalido", "El cuerpo de la petición no es válido"),
                        error(BusinessException.class, 400, "cuerpo_invalido", "El cuerpo de la petición no es válido"))))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> deviceDeliveryRouter(DeviceDeliveryController controller) {
        return route()
                .POST(CONTRACT_BASE + "/ventas/{ventaId}/entrega", controller::report)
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
    public RouterFunction<ServerResponse> machineSaleDeviceRouter(MachineSaleDeviceController controller) {
        return route()
                .GET("/api/device/sales/active", controller::getActiveSale)
                .POST("/api/device/sales/confirm-delivery", controller::confirmSaleDelivery)
                .build();
    }

    private Map.Entry<Class<? extends Exception>, DeviceError> error(Class<? extends Exception> type, int status,
                                                                    String code, String message) {
        return Map.entry(type, new DeviceError(status, code, message));
    }
}
