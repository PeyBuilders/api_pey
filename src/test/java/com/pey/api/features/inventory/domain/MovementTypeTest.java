package com.pey.api.features.inventory.domain;

import com.pey.api.features.inventory.domain.entities.MovementType;
import com.pey.api.features.inventory.domain.exceptions.InvalidStockMovementException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MovementTypeTest {

    @Test
    void recargaSuma() {
        assertEquals(5, MovementType.RESTOCK.toDelta(5));
    }

    @Test
    void mermaResta() {
        assertEquals(-3, MovementType.WASTE.toDelta(3));
    }

    @Test
    void ajusteConservaElSigno() {
        assertEquals(-2, MovementType.ADJUSTMENT.toDelta(-2));
        assertEquals(4, MovementType.ADJUSTMENT.toDelta(4));
    }

    @Test
    void rechazaCantidadesInvalidas() {
        assertThrows(InvalidStockMovementException.class, () -> MovementType.RESTOCK.toDelta(0));
        assertThrows(InvalidStockMovementException.class, () -> MovementType.RESTOCK.toDelta(-1));
        assertThrows(InvalidStockMovementException.class, () -> MovementType.WASTE.toDelta(-1));
        assertThrows(InvalidStockMovementException.class, () -> MovementType.ADJUSTMENT.toDelta(0));
    }
}
