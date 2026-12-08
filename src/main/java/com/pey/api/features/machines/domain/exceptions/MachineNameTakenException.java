package com.pey.api.features.machines.domain.exceptions;

public class MachineNameTakenException extends RuntimeException {
    public MachineNameTakenException() {
        super("Ya tienes una máquina con ese nombre");
    }
}
