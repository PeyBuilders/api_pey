package com.pey.api.features.machines.application.usecases;

import com.pey.api.features.machines.application.services.SaleDeliveryRecorder;
import com.pey.api.features.machines.domain.exceptions.MachineSaleNotFoundException;
import com.pey.api.core.transaction.TransactionRunner;
import com.pey.api.features.machines.application.dto.request.ConfirmMachineSaleRequest;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.machines.domain.entities.SaleDeliveryConfirmation;
import com.pey.api.features.machines.domain.repositories.MachineSaleRepository;
import com.pey.api.features.machines.domain.services.MachineAuthenticator;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ConfirmMachineSaleDeliveryTest {
    private final MachineAuthenticator authenticator = mock(MachineAuthenticator.class);
    private final MachineSaleRepository repository = mock(MachineSaleRepository.class);
    private final TransactionRunner transactions = new TransactionRunner() {
        @Override
        public <T> T run(java.util.function.Supplier<T> action) {
            return action.get();
        }
    };
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-09T08:00:00Z"), ZoneOffset.UTC);
    private final ConfirmMachineSaleDelivery useCase =
            new ConfirmMachineSaleDelivery(authenticator,
                    new SaleDeliveryRecorder(repository, transactions, clock));

    @Test
    void confirmaEntregaDetectadaPorElSensor() {
        when(authenticator.authenticate("machine-key")).thenReturn(Machine.builder().id(1L).userId(1L).name("M1").apiKeyHash("hash").active(true).build());
        when(repository.confirmDelivery(eq(1L), eq(15L), eq(true), any()))
                .thenReturn(SaleDeliveryConfirmation.CONFIRMED);

        var response = useCase.execute("machine-key", new ConfirmMachineSaleRequest(15L, true));

        assertEquals("DELIVERED", response.status());
        assertEquals(15L, response.saleId());
        assertEquals(true, response.confirmed());
    }

    @Test
    void confirmaFallaCuandoElSensorNoDetectaLaCaida() {
        when(authenticator.authenticate("machine-key")).thenReturn(Machine.builder().id(1L).userId(1L).name("M1").apiKeyHash("hash").active(true).build());
        when(repository.confirmDelivery(eq(1L), eq(15L), eq(false), any()))
                .thenReturn(SaleDeliveryConfirmation.CONFIRMED);

        var response = useCase.execute("machine-key", new ConfirmMachineSaleRequest(15L, false));

        assertEquals("DELIVERY_FAILED", response.status());
    }

    @Test
    void rechazaVentasQueNoPertenecenALaMaquina() {
        when(authenticator.authenticate("machine-key")).thenReturn(Machine.builder().id(1L).userId(1L).name("M1").apiKeyHash("hash").active(true).build());
        when(repository.confirmDelivery(eq(1L), eq(99L), anyBoolean(), any()))
                .thenReturn(SaleDeliveryConfirmation.NOT_FOUND);

        assertThrows(MachineSaleNotFoundException.class,
                () -> useCase.execute("machine-key", new ConfirmMachineSaleRequest(99L, true)));
    }

    @Test
    void unaConfirmacionRepetidaEsIdempotente() {
        when(authenticator.authenticate("machine-key")).thenReturn(Machine.builder().id(1L).userId(1L).name("M1").apiKeyHash("hash").active(true).build());
        when(repository.confirmDelivery(eq(1L), eq(15L), eq(true), any()))
                .thenReturn(SaleDeliveryConfirmation.ALREADY_CONFIRMED);

        var response = useCase.execute("machine-key", new ConfirmMachineSaleRequest(15L, true));

        assertFalse(response.confirmed());
        assertEquals("DELIVERED", response.status());
    }
}
