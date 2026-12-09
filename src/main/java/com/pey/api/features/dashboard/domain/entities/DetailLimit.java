package com.pey.api.features.dashboard.domain.entities;

import com.pey.api.features.dashboard.domain.exceptions.InvalidDashboardQueryException;

public record DetailLimit(int value) {

    public static final int DEFAULT = 50;
    public static final int MAX = 200;

    public static DetailLimit of(String raw) {
        if (raw == null || raw.isBlank()) {
            return new DetailLimit(DEFAULT);
        }
        int parsed;
        try {
            parsed = Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new InvalidDashboardQueryException("El parámetro 'limit' debe ser numérico");
        }
        if (parsed < 1 || parsed > MAX) {
            throw new InvalidDashboardQueryException("El parámetro 'limit' debe estar entre 1 y " + MAX);
        }
        return new DetailLimit(parsed);
    }
}
