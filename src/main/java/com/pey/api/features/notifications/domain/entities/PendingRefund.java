package com.pey.api.features.notifications.domain.entities;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PendingRefund {

    private Long paymentId;
    private Long ownerId;
    private String machineName;
    private int laneNumber;
    private String outcome;
    private BigDecimal amount;
}
