package com.pey.api.features.sales.infrastructure.routes;

import com.pey.api.core.web.RequestReader;
import com.pey.api.features.machines.domain.exceptions.InvalidMachineKeyException;
import com.pey.api.features.sales.application.dto.request.StartSaleRequest;
import com.pey.api.features.sales.application.dto.response.DeviceCancelResponse;
import com.pey.api.features.sales.application.dto.response.DeviceConfigResponse;
import com.pey.api.features.sales.application.dto.response.DeviceLaneResponse;
import com.pey.api.features.sales.application.dto.response.DeviceSaleResponse;
import com.pey.api.features.sales.application.dto.response.StartSaleResponse;
import com.pey.api.features.sales.application.usecases.CancelDeviceSale;
import com.pey.api.features.sales.application.usecases.GetDeviceConfig;
import com.pey.api.features.sales.application.usecases.GetDeviceSale;
import com.pey.api.features.sales.application.usecases.StartSale;
import com.pey.api.features.sales.domain.entities.DeviceSaleState;
import com.pey.api.features.sales.domain.exceptions.SaleAlreadyPaidException;
import com.pey.api.features.sales.infrastructure.controllers.DeviceSaleController;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DeviceSaleContractTest {

    private static final String HEADER = "X-Maquina-Clave";
    private static final String BASE = "/api/maquinas/7";

    private final GetDeviceConfig config = mock(GetDeviceConfig.class);
    private final StartSale startSale = mock(StartSale.class);
    private final GetDeviceSale find = mock(GetDeviceSale.class);
    private final CancelDeviceSale cancel = mock(CancelDeviceSale.class);
    private final MockMvc mvc = MockMvcBuilders.routerFunctions(new SalesRoutes().deviceSaleRouter(
            new DeviceSaleController(config, startSale, find, cancel,
                    new RequestReader(Validation.buildDefaultValidatorFactory().getValidator())))).build();

    @Test
    void configuracion() throws Exception {
        when(config.execute("mk", "7")).thenReturn(new DeviceConfigResponse(
                List.of(new DeviceLaneResponse(1, "Agua", new BigDecimal("15.50"), 4))));

        mvc.perform(get(BASE + "/config").header(HEADER, "mk"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.carriles[0].carril").value(1))
                .andExpect(jsonPath("$.carriles[0].nombre").value("Agua"))
                .andExpect(jsonPath("$.carriles[0].precio").value(15.5))
                .andExpect(jsonPath("$.carriles[0].existencias").value(4));
    }

    @Test
    void inicioDeVenta() throws Exception {
        when(startSale.execute("mk", "7", new StartSaleRequest(1))).thenReturn(new StartSaleResponse(
                42L, "qr", LocalDateTime.of(2030, 1, 1, 0, 0), new BigDecimal("15.50"), 360));

        mvc.perform(post(BASE + "/ventas").header(HEADER, "mk")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"carril\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ventaId").value("42"))
                .andExpect(jsonPath("$.qr").value("qr"))
                .andExpect(jsonPath("$.monto").value(15.5))
                .andExpect(jsonPath("$.expiraEnSeg").value(360));
    }

    @Test
    void consultaYCancelacion() throws Exception {
        when(find.execute("mk", "7", "42")).thenReturn(DeviceSaleResponse.from(DeviceSaleState.PENDING));
        when(cancel.execute("mk", "7", "42")).thenReturn(new DeviceCancelResponse(true));

        mvc.perform(get(BASE + "/ventas/42").header(HEADER, "mk"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("pendiente"));
        mvc.perform(post(BASE + "/ventas/42/cancelar").header(HEADER, "mk"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
    }

    @Test
    void errores() throws Exception {
        when(config.execute(null, "7")).thenThrow(new InvalidMachineKeyException());
        when(cancel.execute("mk", "7", "42")).thenThrow(new SaleAlreadyPaidException());

        mvc.perform(get(BASE + "/config"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("clave_invalida"));
        mvc.perform(post(BASE + "/ventas").header(HEADER, "mk")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"carril\":99}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("carril_invalido"));
        mvc.perform(post(BASE + "/ventas/42/cancelar").header(HEADER, "mk"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("ya_pagada"));
    }
}
