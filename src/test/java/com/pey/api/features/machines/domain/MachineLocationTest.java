package com.pey.api.features.machines.domain;

import com.pey.api.features.machines.domain.entities.Machine;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MachineLocationTest {

    private final Machine machine = Machine.register(1L, "Expendedora 1", "Cafetería", "hash");

    @Test
    void unaMaquinaNuevaNoTieneCoordenadas() {
        assertNull(machine.getLatitude());
        assertNull(machine.getLongitude());
    }

    @Test
    void redondeaASeisDecimales() {
        machine.locate(new BigDecimal("19.432608123456789"), new BigDecimal("-99.133208987654321"));
        assertEquals(new BigDecimal("19.432608"), machine.getLatitude());
        assertEquals(new BigDecimal("-99.133209"), machine.getLongitude());
    }

    @Test
    void sinCoordenadasConservaLasGuardadas() {
        machine.locate(new BigDecimal("19.5"), new BigDecimal("-99.5"));
        machine.locate(null, null);
        assertEquals(new BigDecimal("19.500000"), machine.getLatitude());
        assertEquals(new BigDecimal("-99.500000"), machine.getLongitude());
    }
}
