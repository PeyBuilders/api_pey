package com.pey.api.features.dashboard.domain.exceptions;

public class ViewerUserNotFoundException extends RuntimeException {
    public ViewerUserNotFoundException() {
        super("No existe un usuario con ese email");
    }
}
