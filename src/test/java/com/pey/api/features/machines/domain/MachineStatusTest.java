package com.pey.api.features.machines.domain;

import com.pey.api.features.machines.domain.entities.MachineStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MachineStatusTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 8, 12, 0, 0);

    @Test
    void sinLatidosEstaFueraDeLinea() {
        assertFalse(MachineStatus.unknown(1L).isOnline(NOW));
    }

    @Test
    void enLineaDentroDeTreintaSegundos() {
        MachineStatus status = MachineStatus.unknown(1L);
        status.heartbeat("1.0", NOW.minusSeconds(30));
        assertTrue(status.isOnline(NOW));
    }

    @Test
    void fueraDeLineaDespuesDeTreintaSegundos() {
        MachineStatus status = MachineStatus.unknown(1L);
        status.heartbeat("1.0", NOW.minusSeconds(31));
        assertFalse(status.isOnline(NOW));
    }

    @Test
    void latidoSinVersionConservaLaAnterior() {
        MachineStatus status = MachineStatus.unknown(1L);
        status.heartbeat("1.0", NOW);
        status.heartbeat("  ", NOW);
        assertEquals("1.0", status.getFirmwareVersion());
    }
}
