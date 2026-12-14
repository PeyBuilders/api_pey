package com.pey.api.features.recommendations.infrastructure.handlers;

import com.pey.api.core.exception.ErrorResponse;
import com.pey.api.features.recommendations.domain.exceptions.NoProductsAvailableException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RecommendationExceptionHandler {
    @ExceptionHandler(NoProductsAvailableException.class)
    public ResponseEntity<ErrorResponse> handleNoProducts(NoProductsAvailableException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(409, ex.getMessage()));
    }
}
