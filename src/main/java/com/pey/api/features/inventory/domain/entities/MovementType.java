package com.pey.api.features.inventory.domain.entities;

import com.pey.api.features.inventory.domain.exceptions.InvalidStockMovementException;

public enum MovementType {
    RESTOCK {
        @Override
        public int toDelta(int quantity) {
            requirePositive(quantity, "La recarga debe ser mayor a 0");
            return quantity;
        }
    },
    WASTE {
        @Override
        public int toDelta(int quantity) {
            requirePositive(quantity, "La merma debe ser mayor a 0");
            return -quantity;
        }
    },
    ADJUSTMENT {
        @Override
        public int toDelta(int quantity) {
            if (quantity == 0) {
                throw new InvalidStockMovementException("El ajuste no puede ser 0");
            }
            return quantity;
        }
    };

    public abstract int toDelta(int quantity);

    private static void requirePositive(int quantity, String message) {
        if (quantity <= 0) {
            throw new InvalidStockMovementException(message);
        }
    }
}
