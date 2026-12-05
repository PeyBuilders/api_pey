package com.pey.api.features.payments.infrastructure.handlers;

import com.pey.api.core.exception.ErrorResponse;
import com.pey.api.features.payments.domain.exceptions.PaymentAlreadyRefundedException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PaymentExceptionHandler {

    @ExceptionHandler(PaymentAlreadyRefundedException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyRefunded(PaymentAlreadyRefundedException ex) {
        return ResponseEntity.badRequest().body(ErrorResponse.of(400, ex.getMessage()));
    }
}
