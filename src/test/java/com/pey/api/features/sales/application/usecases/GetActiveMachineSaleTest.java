package com.pey.api.features.sales.application.usecases;

import com.pey.api.features.machines.domain.services.DeviceAccess;
import com.pey.api.features.machines.domain.entities.Machine;
import com.pey.api.features.sales.domain.entities.PendingMachineSale;
import com.pey.api.features.sales.domain.repositories.MachineSaleRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class GetActiveMachineSaleTest {
    private final DeviceAccess deviceAccess = mock(DeviceAccess.class);
    private final MachineSaleRepository repository = mock(MachineSaleRepository.class);
    private final GetActiveMachineSale useCase = new GetActiveMachineSale(deviceAccess, repository);

    @Test
    void devuelveVentaPagadaYCarrilAbriendoLaSesion() {
        when(deviceAccess.open("machine-key")).thenReturn(Machine.builder().id(8L).userId(1L).name("M1").apiKeyHash("hash").active(true).build());
        when(repository.findPendingByMachineId(8L))
                .thenReturn(Optional.of(new PendingMachineSale(42L, 3, "PAID")));

        var response = useCase.execute("machine-key");

        assertEquals(42L, response.sale().saleId());
        assertEquals(3, response.sale().laneNumber());
        assertEquals("PAID", response.sale().status());
        verify(deviceAccess).open("machine-key");
        verify(repository).findPendingByMachineId(8L);
    }

    @Test
    void devuelveVentaNulaCuandoNoHayEntregasPendientes() {
        when(deviceAccess.open("machine-key")).thenReturn(Machine.builder().id(8L).userId(1L).name("M1").apiKeyHash("hash").active(true).build());
        when(repository.findPendingByMachineId(8L)).thenReturn(Optional.empty());

        var response = useCase.execute("machine-key");

        assertNull(response.sale());
    }
}
