package com.pey.api.features.sales.infrastructure.handlers;

import com.pey.api.features.sales.domain.exceptions.MachineSaleNotPendingException;
import com.pey.api.core.exception.ErrorResponse;
import com.pey.api.features.sales.domain.exceptions.ActiveSaleException;
import com.pey.api.features.sales.domain.exceptions.SaleUnavailableException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SalesExceptionHandler {
    @ExceptionHandler(MachineSaleNotPendingException.class)
    public ResponseEntity<ErrorResponse> handleSaleNotPending(MachineSaleNotPendingException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of(400, "La venta no está pendiente para esta máquina"));
    }

    @ExceptionHandler(ActiveSaleException.class)
    public ResponseEntity<ErrorResponse> handleActiveSale(ActiveSaleException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(409, ex.getMessage()));
    }

    @ExceptionHandler(SaleUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleUnavailable(SaleUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(409, ex.getMessage()));
    }
}
