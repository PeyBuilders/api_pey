package com.pey.api.features.inventory.infrastructure.handlers;

import com.pey.api.core.exception.ErrorResponse;
import com.pey.api.features.inventory.domain.exceptions.InvalidStockMovementException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class InventoryExceptionHandler {

    @ExceptionHandler(InvalidStockMovementException.class)
    public ResponseEntity<ErrorResponse> handleInvalid(InvalidStockMovementException ex) {
        return ResponseEntity.badRequest().body(ErrorResponse.of(400, ex.getMessage()));
    }
}
