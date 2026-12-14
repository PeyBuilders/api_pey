package com.pey.api.features.sales.domain.entities;

public enum DeviceSaleState {
    PENDING("pendiente"),
    PAID("pagada"),
    EXPIRED("vencida"),
    CANCELLED("cancelada");

    private final String code;

    DeviceSaleState(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
