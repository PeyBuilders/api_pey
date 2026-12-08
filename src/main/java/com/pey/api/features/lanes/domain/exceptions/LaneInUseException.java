package com.pey.api.features.lanes.domain.exceptions;

public class LaneInUseException extends RuntimeException {
    public LaneInUseException() {
        super("El carril tiene ventas; deshabilítalo en lugar de borrarlo");
    }
}
