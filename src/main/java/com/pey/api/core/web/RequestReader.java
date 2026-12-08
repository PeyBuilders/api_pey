package com.pey.api.core.web;

import com.pey.api.core.exception.BusinessException;
import com.pey.api.core.exception.UnauthorizedException;
import com.pey.api.core.exception.ValidationException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class RequestReader {

    private final Validator validator;

    public <T> T body(ServerRequest request, Class<T> type) throws Exception {
        T body = request.body(type);
        if (body == null) {
            throw new BusinessException("El cuerpo de la petición es obligatorio");
        }
        Set<ConstraintViolation<T>> violations = validator.validate(body);
        if (!violations.isEmpty()) {
            Map<String, String> errors = new LinkedHashMap<>();
            violations.forEach(v -> errors.putIfAbsent(v.getPropertyPath().toString(), v.getMessage()));
            throw new ValidationException(errors);
        }
        return body;
    }

    public <T> T optionalBody(ServerRequest request, Class<T> type) throws Exception {
        if (request.headers().contentLength().orElse(0) == 0) {
            return null;
        }
        return body(request, type);
    }

    public Long pathId(ServerRequest request, String name) {
        try {
            return Long.valueOf(request.pathVariable(name));
        } catch (NumberFormatException e) {
            throw new BusinessException("El parámetro '" + name + "' debe ser numérico");
        }
    }

    public Long userId(ServerRequest request) {
        return request.principal()
                .map(Principal::getName)
                .map(Long::valueOf)
                .orElseThrow(() -> new UnauthorizedException("No autenticado"));
    }
}
