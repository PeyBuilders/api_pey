package com.pey.api.features.refunds.infrastructure.handlers;

import com.pey.api.core.exception.ErrorResponse;
import com.pey.api.features.refunds.domain.exceptions.InvalidRefundStatusException;
import com.pey.api.features.refunds.domain.exceptions.RefundAlreadyDoneException;
import com.pey.api.features.refunds.domain.exceptions.RefundNotAllowedException;
import com.pey.api.features.refunds.domain.exceptions.RefundNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RefundExceptionHandler {

    @ExceptionHandler(RefundNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(RefundNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse.of(404, ex.getMessage()));
    }

    @ExceptionHandler(RefundAlreadyDoneException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyDone(RefundAlreadyDoneException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(409, ex.getMessage()));
    }

    @ExceptionHandler(RefundNotAllowedException.class)
    public ResponseEntity<ErrorResponse> handleNotAllowed(RefundNotAllowedException ex) {
        return ResponseEntity.badRequest().body(ErrorResponse.of(400, ex.getMessage()));
    }

    @ExceptionHandler(InvalidRefundStatusException.class)
    public ResponseEntity<ErrorResponse> handleInvalidStatus(InvalidRefundStatusException ex) {
        return ResponseEntity.badRequest().body(ErrorResponse.of(400, ex.getMessage()));
    }
}
