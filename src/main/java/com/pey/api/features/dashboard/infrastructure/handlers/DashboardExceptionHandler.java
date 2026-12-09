package com.pey.api.features.dashboard.infrastructure.handlers;

import com.pey.api.core.exception.ErrorResponse;
import com.pey.api.features.dashboard.domain.exceptions.InvalidDashboardQueryException;
import com.pey.api.features.dashboard.domain.exceptions.InvalidViewerException;
import com.pey.api.features.dashboard.domain.exceptions.ViewerAlreadyAddedException;
import com.pey.api.features.dashboard.domain.exceptions.ViewerUserNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DashboardExceptionHandler {

    @ExceptionHandler(InvalidDashboardQueryException.class)
    public ResponseEntity<ErrorResponse> handleInvalidQuery(InvalidDashboardQueryException ex) {
        return ResponseEntity.badRequest().body(ErrorResponse.of(400, ex.getMessage()));
    }

    @ExceptionHandler(InvalidViewerException.class)
    public ResponseEntity<ErrorResponse> handleInvalidViewer(InvalidViewerException ex) {
        return ResponseEntity.badRequest().body(ErrorResponse.of(400, ex.getMessage()));
    }

    @ExceptionHandler(ViewerUserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(ViewerUserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse.of(404, ex.getMessage()));
    }

    @ExceptionHandler(ViewerAlreadyAddedException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyAdded(ViewerAlreadyAddedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(409, ex.getMessage()));
    }
}
