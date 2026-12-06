package com.pey.api.features.charges.infrastructure.handlers;

import com.pey.api.core.exception.ErrorResponse;
import com.pey.api.features.charges.domain.exceptions.PaymentProviderException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ChargeExceptionHandler {

    @ExceptionHandler(PaymentProviderException.class)
    public ResponseEntity<ErrorResponse> handleProvider(PaymentProviderException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(ErrorResponse.of(502, ex.getMessage()));
    }
}
