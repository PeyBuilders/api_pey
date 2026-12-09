package com.pey.api.features.notifications.domain.entities;

public enum AlertType {
    LOW_STOCK("Pocas existencias"),
    EMPTY("Carril vacío"),
    REFUND_PENDING("Devolución pendiente");

    private final String title;

    AlertType(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}
