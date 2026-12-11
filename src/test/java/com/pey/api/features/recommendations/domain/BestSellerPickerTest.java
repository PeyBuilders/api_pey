package com.pey.api.features.recommendations.domain;

import com.pey.api.features.recommendations.domain.exceptions.NoProductsAvailableException;
import com.pey.api.features.recommendations.domain.services.BestSellerPicker;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.pey.api.features.recommendations.domain.CandidateFixtures.candidate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BestSellerPickerTest {

    private final BestSellerPicker picker = new BestSellerPicker();

    @Test
    void priorizaLoMasVendidoALaHora() {
        var picked = picker.pick(List.of(candidate(1, "Papas", 0, 50), candidate(2, "Café", 3, 5)));
        assertEquals(2, picked.getLaneNumber());
    }

    @Test
    void sinVentasALaHoraUsaLoMasVendidoEnGeneral() {
        var picked = picker.pick(List.of(candidate(1, "Papas", 0, 2), candidate(2, "Café", 0, 9)));
        assertEquals(2, picked.getLaneNumber());
    }

    @Test
    void sinVentasEligeElCarrilMasBajo() {
        var picked = picker.pick(List.of(candidate(3, "Agua", 0, 0), candidate(1, "Papas", 0, 0)));
        assertEquals(1, picked.getLaneNumber());
    }

    @Test
    void sinCandidatosLanzaExcepcion() {
        assertThrows(NoProductsAvailableException.class, () -> picker.pick(List.of()));
    }
}
