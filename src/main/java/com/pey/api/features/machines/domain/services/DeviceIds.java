package com.pey.api.features.machines.domain.services;

import java.util.Optional;

public final class DeviceIds {

    private DeviceIds() {
    }

    public static Optional<Long> parse(String value) {
        try {
            return Optional.of(Long.valueOf(value));
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }
}
