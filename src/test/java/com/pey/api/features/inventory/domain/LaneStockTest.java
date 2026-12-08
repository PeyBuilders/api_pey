package com.pey.api.features.inventory.domain;

import com.pey.api.features.inventory.domain.entities.LaneStock;
import com.pey.api.features.inventory.domain.entities.MovementType;
import com.pey.api.features.inventory.domain.entities.StockMovement;
import com.pey.api.features.inventory.domain.exceptions.InvalidStockMovementException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaneStockTest {

    private LaneStock stock(Long productId, int stock, int available) {
        return LaneStock.builder().laneId(1L).productId(productId).capacity(10).enabled(true)
                .stock(stock).available(available).build();
    }

    private StockMovement movement(MovementType type, int quantity) {
        return StockMovement.record(1L, type, quantity, null);
    }

    @Test
    void permiteRecargarHastaLaCapacidad() {
        assertDoesNotThrow(() -> stock(1L, 4, 4).ensureCanApply(movement(MovementType.RESTOCK, 6)));
    }

    @Test
    void rechazaSuperarLaCapacidad() {
        assertThrows(InvalidStockMovementException.class,
                () -> stock(1L, 4, 4).ensureCanApply(movement(MovementType.RESTOCK, 7)));
    }

    @Test
    void rechazaQuedarEnNegativo() {
        assertThrows(InvalidStockMovementException.class,
                () -> stock(1L, 2, 2).ensureCanApply(movement(MovementType.WASTE, 3)));
    }

    @Test
    void rechazaRecargarSinProducto() {
        assertThrows(InvalidStockMovementException.class,
                () -> stock(null, 0, 0).ensureCanApply(movement(MovementType.RESTOCK, 1)));
    }

    @Test
    void permiteVaciarSinProducto() {
        assertDoesNotThrow(() -> stock(null, 2, 2).ensureCanApply(movement(MovementType.WASTE, 2)));
    }

    @Test
    void soloVendeConProductoYDisponible() {
        assertTrue(stock(1L, 3, 1).canSell());
        assertFalse(stock(1L, 3, 0).canSell());
        assertFalse(stock(null, 3, 3).canSell());
    }
}
