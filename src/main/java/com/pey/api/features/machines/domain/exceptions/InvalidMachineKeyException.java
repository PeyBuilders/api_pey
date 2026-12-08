package com.pey.api.features.machines.domain.exceptions;

public class InvalidMachineKeyException extends RuntimeException {
    public InvalidMachineKeyException() {
        super("Clave de máquina inválida o máquina desactivada");
    }
}
