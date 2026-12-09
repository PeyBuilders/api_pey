package com.pey.api.features.notifications.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LaneSnapshot {

    private Long laneId;
    private Long ownerId;
    private String machineName;
    private int laneNumber;
    private String productName;
    private int stock;
    private StockLevel level;
}
