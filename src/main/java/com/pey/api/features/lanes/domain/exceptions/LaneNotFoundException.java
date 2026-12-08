package com.pey.api.features.lanes.domain.exceptions;

public class LaneNotFoundException extends RuntimeException {
    public LaneNotFoundException() {
        super("Carril no encontrado");
    }
}
