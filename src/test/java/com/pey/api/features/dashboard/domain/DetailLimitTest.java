package com.pey.api.features.dashboard.domain;

import com.pey.api.features.dashboard.domain.entities.DetailLimit;
import com.pey.api.features.dashboard.domain.exceptions.InvalidDashboardQueryException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DetailLimitTest {

    @Test
    void usaElValorPorDefecto() {
        assertEquals(DetailLimit.DEFAULT, DetailLimit.of(null).value());
    }

    @Test
    void aceptaUnValorValido() {
        assertEquals(10, DetailLimit.of("10").value());
    }

    @Test
    void rechazaValoresFueraDeRango() {
        assertThrows(InvalidDashboardQueryException.class, () -> DetailLimit.of("0"));
        assertThrows(InvalidDashboardQueryException.class, () -> DetailLimit.of("500"));
        assertThrows(InvalidDashboardQueryException.class, () -> DetailLimit.of("abc"));
    }
}
