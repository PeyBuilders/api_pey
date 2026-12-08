package com.pey.api.features.machines.domain.exceptions;

public class MachineNotFoundException extends RuntimeException {
    public MachineNotFoundException() {
        super("Máquina no encontrada");
    }
}
