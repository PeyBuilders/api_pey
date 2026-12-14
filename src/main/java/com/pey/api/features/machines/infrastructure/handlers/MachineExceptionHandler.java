package com.pey.api.features.machines.infrastructure.handlers;

import com.pey.api.core.exception.ErrorResponse;
import com.pey.api.features.machines.domain.exceptions.MachineSaleNotPendingException;
import com.pey.api.features.machines.domain.exceptions.InvalidMachineKeyException;
import com.pey.api.features.machines.domain.exceptions.MachineNameTakenException;
import com.pey.api.features.machines.domain.exceptions.MachineNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MachineExceptionHandler {

    @ExceptionHandler(MachineSaleNotPendingException.class)
    public ResponseEntity<ErrorResponse> handleSaleNotPending(MachineSaleNotPendingException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(400, "La venta no está pendiente para esta máquina"));
    }

    @ExceptionHandler(MachineNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(MachineNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse.of(404, ex.getMessage()));
    }

    @ExceptionHandler(MachineNameTakenException.class)
    public ResponseEntity<ErrorResponse> handleNameTaken(MachineNameTakenException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(409, ex.getMessage()));
    }

    @ExceptionHandler(InvalidMachineKeyException.class)
    public ResponseEntity<ErrorResponse> handleInvalidKey(InvalidMachineKeyException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ErrorResponse.of(401, ex.getMessage()));
    }
}
