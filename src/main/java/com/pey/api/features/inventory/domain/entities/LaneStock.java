package com.pey.api.features.inventory.domain.entities;

import com.pey.api.features.inventory.domain.exceptions.InvalidStockMovementException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LaneStock {

    private Long laneId;
    private Long machineId;
    private int laneNumber;
    private Long productId;
    private String productName;
    private BigDecimal price;
    private int capacity;
    private int lowStockThreshold;
    private boolean enabled;
    private int stock;
    private int reserved;
    private int available;
    private StockStatus status;

    public void ensureCanApply(StockMovement movement) {
        int result = stock + movement.getQuantityDelta();
        if (movement.getQuantityDelta() > 0 && productId == null) {
            throw new InvalidStockMovementException("Asigna un producto al carril antes de recargarlo");
        }
        if (result < 0) {
            throw new InvalidStockMovementException("No hay suficientes existencias: quedan " + stock);
        }
        if (result > capacity) {
            throw new InvalidStockMovementException("Supera la capacidad del carril: caben " + (capacity - stock) + " más");
        }
    }

    public boolean canSell() {
        return enabled && productId != null && available > 0;
    }
}
