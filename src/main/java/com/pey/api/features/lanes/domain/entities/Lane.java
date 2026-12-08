package com.pey.api.features.lanes.domain.entities;

import com.pey.api.features.lanes.domain.exceptions.InvalidLaneConfigException;
import com.pey.api.features.lanes.domain.exceptions.LaneNotFoundException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Lane {

    public static final int MIN_NUMBER = 1;
    public static final int MAX_NUMBER = 12;

    private Long id;
    private Long machineId;
    private int laneNumber;
    private Long productId;
    private BigDecimal price;
    private int capacity;
    private int lowStockThreshold;
    private boolean enabled;
    private LocalDateTime createdAt;

    public static Lane create(Long machineId, int laneNumber, int capacity, int lowStockThreshold) {
        if (laneNumber < MIN_NUMBER || laneNumber > MAX_NUMBER) {
            throw new InvalidLaneConfigException("El número de carril debe estar entre 1 y 12");
        }
        Lane lane = Lane.builder()
                .machineId(machineId)
                .laneNumber(laneNumber)
                .enabled(true)
                .build();
        lane.configure(capacity, lowStockThreshold);
        return lane;
    }

    public void ensureBelongsTo(Long machineId) {
        if (!this.machineId.equals(machineId)) {
            throw new LaneNotFoundException();
        }
    }

    public void configure(int capacity, int lowStockThreshold) {
        if (capacity <= 0) {
            throw new InvalidLaneConfigException("La capacidad debe ser mayor a 0");
        }
        if (lowStockThreshold < 0 || lowStockThreshold >= capacity) {
            throw new InvalidLaneConfigException("El umbral de aviso debe ser mayor o igual a 0 y menor que la capacidad");
        }
        this.capacity = capacity;
        this.lowStockThreshold = lowStockThreshold;
    }

    public void assignProduct(Long productId, BigDecimal price) {
        if (productId == null || price == null || price.signum() <= 0) {
            throw new InvalidLaneConfigException("El carril necesita un producto y un precio mayor a 0");
        }
        this.productId = productId;
        this.price = price;
    }

    public void clearProduct() {
        this.productId = null;
        this.price = null;
    }

    public boolean hasProduct() {
        return productId != null;
    }

    public void enable() {
        this.enabled = true;
    }

    public void disable() {
        this.enabled = false;
    }
}
