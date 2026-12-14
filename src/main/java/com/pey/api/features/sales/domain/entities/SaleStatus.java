package com.pey.api.features.sales.domain.entities;

public enum SaleStatus {
    CREATED(DeviceSaleState.PENDING),
    QR_SHOWN(DeviceSaleState.PENDING),
    PAID(DeviceSaleState.PAID),
    DELIVERED(DeviceSaleState.PAID),
    DELIVERY_FAILED(DeviceSaleState.PAID),
    EXPIRED(DeviceSaleState.EXPIRED),
    PAID_AFTER_EXPIRY(DeviceSaleState.EXPIRED),
    CANCELLED(DeviceSaleState.CANCELLED);

    private final DeviceSaleState deviceState;

    SaleStatus(DeviceSaleState deviceState) {
        this.deviceState = deviceState;
    }

    public DeviceSaleState deviceState() {
        return deviceState;
    }
}
