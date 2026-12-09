package com.pey.api.features.notifications.domain.entities;

public enum StockLevel {
    OK(0, null),
    LOW(1, AlertType.LOW_STOCK),
    EMPTY(2, AlertType.EMPTY);

    private final int severity;
    private final AlertType alertType;

    StockLevel(int severity, AlertType alertType) {
        this.severity = severity;
        this.alertType = alertType;
    }

    public boolean isWorseThan(StockLevel other) {
        return severity > other.severity;
    }

    public AlertType alertType() {
        return alertType;
    }
}
