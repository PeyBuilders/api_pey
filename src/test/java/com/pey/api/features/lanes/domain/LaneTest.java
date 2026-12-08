package com.pey.api.features.lanes.domain;

import com.pey.api.features.lanes.domain.entities.Lane;
import com.pey.api.features.lanes.domain.exceptions.InvalidLaneConfigException;
import com.pey.api.features.lanes.domain.exceptions.LaneNotFoundException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaneTest {

    @Test
    void creaVacioYHabilitado() {
        Lane lane = Lane.create(1L, 3, 10, 2);
        assertFalse(lane.hasProduct());
        assertTrue(lane.isEnabled());
        assertEquals(3, lane.getLaneNumber());
    }

    @Test
    void rechazaNumeroFueraDeRango() {
        assertThrows(InvalidLaneConfigException.class, () -> Lane.create(1L, 0, 10, 2));
        assertThrows(InvalidLaneConfigException.class, () -> Lane.create(1L, 13, 10, 2));
    }

    @Test
    void rechazaUmbralInvalido() {
        assertThrows(InvalidLaneConfigException.class, () -> Lane.create(1L, 1, 5, 5));
        assertThrows(InvalidLaneConfigException.class, () -> Lane.create(1L, 1, 5, -1));
        assertThrows(InvalidLaneConfigException.class, () -> Lane.create(1L, 1, 0, 0));
    }

    @Test
    void productoYPrecioVanJuntos() {
        Lane lane = Lane.create(1L, 1, 10, 2);
        lane.assignProduct(5L, new BigDecimal("12.00"));
        assertTrue(lane.hasProduct());
        lane.clearProduct();
        assertNull(lane.getProductId());
        assertNull(lane.getPrice());
        assertThrows(InvalidLaneConfigException.class, () -> lane.assignProduct(5L, BigDecimal.ZERO));
        assertThrows(InvalidLaneConfigException.class, () -> lane.assignProduct(null, BigDecimal.TEN));
    }

    @Test
    void carrilDeOtraMaquinaNoSeEncuentra() {
        Lane lane = Lane.create(1L, 1, 10, 2);
        assertThrows(LaneNotFoundException.class, () -> lane.ensureBelongsTo(2L));
    }
}
