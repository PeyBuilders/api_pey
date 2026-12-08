package com.pey.api.features.machines.infrastructure.adapters;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Sha256MachineKeyServiceTest {

    private final Sha256MachineKeyService service = new Sha256MachineKeyService();

    @Test
    void generaClavesDistintasConPrefijo() {
        String a = service.generate();
        String b = service.generate();
        assertTrue(a.startsWith("mk_"));
        assertNotEquals(a, b);
    }

    @Test
    void elHashEsSha256HexDe64Caracteres() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", service.hash("abc"));
    }
}
