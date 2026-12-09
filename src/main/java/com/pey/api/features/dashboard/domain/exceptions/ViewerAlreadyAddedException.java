package com.pey.api.features.dashboard.domain.exceptions;

public class ViewerAlreadyAddedException extends RuntimeException {
    public ViewerAlreadyAddedException() {
        super("Ese usuario ya puede ver esta máquina");
    }
}
