package com.pey.api.features.sales.application.usecases;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.sales.domain.entities.Sale;
import com.pey.api.features.sales.domain.entities.SaleStatus;
import com.pey.api.features.sales.domain.repositories.SaleRepository;
import com.pey.api.features.sales.domain.exceptions.SaleAlreadyPaidException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CancelDeviceSaleTest {

    private final DeviceAccess deviceAccess = mock(DeviceAccess.class);
    private final SaleRepository sales = mock(SaleRepository.class);
    private final Clock clock = Clock.fixed(Instant.parse("2030-01-01T00:10:00Z"), ZoneOffset.UTC);
    private final CancelDeviceSale useCase =
            new CancelDeviceSale(deviceAccess, sales, new DirectTransactionRunner(), clock);

    @Test
    void cancelaUnaVentaSinPagar() {
        given(SaleStatus.CANCELLED);

        assertEquals(true, useCase.execute("mk", "7", "4").ok());
        verify(sales).cancelUnpaid(4L, LocalDateTime.of(2030, 1, 1, 0, 10));
    }

    @Test
    void unaVentaVencidaRespondeOk() {
        given(SaleStatus.EXPIRED);

        assertEquals(true, useCase.execute("mk", "7", "4").ok());
    }

    @Test
    void noCancelaUnaVentaPagada() {
        given(SaleStatus.PAID);

        assertThrows(SaleAlreadyPaidException.class, () -> useCase.execute("mk", "7", "4"));
    }

    private void given(SaleStatus status) {
        when(deviceAccess.open("mk", "7")).thenReturn(Machine.builder().id(7L).userId(1L).name("M").active(true).build());
        when(sales.findByIdAndMachineId(4L, 7L)).thenReturn(Optional.of(
                new Sale(4L, 3L, 5L, BigDecimal.TEN, status, null, null, null, null)));
    }
}
