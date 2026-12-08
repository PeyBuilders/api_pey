package com.pey.api.features.inventory.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class StockMovement {

    private Long id;
    private Long laneId;
    private MovementType type;
    private int quantityDelta;
    private String reason;
    private LocalDateTime createdAt;

    public static StockMovement record(Long laneId, MovementType type, int quantity, String reason) {
        return StockMovement.builder()
                .laneId(laneId)
                .type(type)
                .quantityDelta(type.toDelta(quantity))
                .reason(reason == null || reason.isBlank() ? null : reason.trim())
                .build();
    }
}
