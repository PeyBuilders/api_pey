package com.pey.api.features.sales.application.usecases;

import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.sales.domain.entities.Sale;
import com.pey.api.features.sales.domain.entities.SaleStatus;
import com.pey.api.features.sales.domain.repositories.SaleRepository;
import com.pey.api.features.sales.domain.entities.CodiCharge;
import com.pey.api.features.sales.domain.exceptions.SaleNotFoundException;
import com.pey.api.features.sales.domain.repositories.CodiChargeRepository;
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

class GetDeviceSaleTest {

    private final DeviceAccess deviceAccess = mock(DeviceAccess.class);
    private final SaleRepository sales = mock(SaleRepository.class);
    private final Clock clock = Clock.fixed(Instant.parse("2030-01-01T00:10:00Z"), ZoneOffset.UTC);
    private final CodiChargeRepository charges = mock(CodiChargeRepository.class);
    private final GetDeviceSale useCase =
            new GetDeviceSale(deviceAccess, sales, charges, clock, Duration.ofSeconds(15));

    @Test
    void traduceElEstadoAlContratoDelDispositivo() {
        given(SaleStatus.DELIVERY_FAILED);
        assertEquals("pagada", useCase.execute("mk", "7", "4").estado());

        given(SaleStatus.PAID_AFTER_EXPIRY);
        assertEquals("vencida", useCase.execute("mk", "7", "4").estado());

        given(SaleStatus.CANCELLED);
        assertEquals("cancelada", useCase.execute("mk", "7", "4").estado());
    }

    @Test
    void unQrSigueElPlazoConSuMargenAntesDeVencer() {
        given(SaleStatus.QR_SHOWN);
        when(charges.findBySaleId(4L)).thenReturn(Optional.of(
                new CodiCharge(4L, "IDC", "qr", LocalDateTime.of(2030, 1, 1, 0, 9, 50))));
        assertEquals("pendiente", useCase.execute("mk", "7", "4").estado());

        when(charges.findBySaleId(4L)).thenReturn(Optional.of(
                new CodiCharge(4L, "IDC", "qr", LocalDateTime.of(2030, 1, 1, 0, 9))));
        assertEquals("vencida", useCase.execute("mk", "7", "4").estado());
    }

    @Test
    void unIdDesconocidoONoNumericoNoExiste() {
        given(SaleStatus.PAID);

        assertThrows(SaleNotFoundException.class, () -> useCase.execute("mk", "7", "99"));
        assertThrows(SaleNotFoundException.class, () -> useCase.execute("mk", "7", "abc"));
    }

    private void given(SaleStatus status) {
        when(deviceAccess.open("mk", "7")).thenReturn(Machine.builder().id(7L).userId(1L).name("M").active(true).build());
        when(sales.findByIdAndMachineId(4L, 7L)).thenReturn(Optional.of(
                new Sale(4L, 3L, 5L, BigDecimal.TEN, status, null, null, null, null)));
    }
}
