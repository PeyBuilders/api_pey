package com.pey.api.features.lanes.infrastructure.handlers;

import com.pey.api.core.exception.ErrorResponse;
import com.pey.api.features.lanes.domain.exceptions.InvalidLaneConfigException;
import com.pey.api.features.lanes.domain.exceptions.LaneInUseException;
import com.pey.api.features.lanes.domain.exceptions.LaneNotFoundException;
import com.pey.api.features.lanes.domain.exceptions.LaneNumberTakenException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LaneExceptionHandler {

    @ExceptionHandler(LaneNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(LaneNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse.of(404, ex.getMessage()));
    }

    @ExceptionHandler({LaneNumberTakenException.class, LaneInUseException.class})
    public ResponseEntity<ErrorResponse> handleConflict(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(409, ex.getMessage()));
    }

    @ExceptionHandler(InvalidLaneConfigException.class)
    public ResponseEntity<ErrorResponse> handleInvalid(InvalidLaneConfigException ex) {
        return ResponseEntity.badRequest().body(ErrorResponse.of(400, ex.getMessage()));
    }
}
