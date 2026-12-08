package com.pey.api.features.lanes.domain.exceptions;

public class LaneNumberTakenException extends RuntimeException {
    public LaneNumberTakenException() {
        super("Ya existe un carril con ese número en la máquina");
    }
}
