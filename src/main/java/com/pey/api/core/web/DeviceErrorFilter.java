package com.pey.api.core.web;

import org.springframework.web.servlet.function.HandlerFilterFunction;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;
import java.util.Map;

public class DeviceErrorFilter implements HandlerFilterFunction<ServerResponse, ServerResponse> {

    private final Map<Class<? extends Exception>, DeviceError> errors;

    public DeviceErrorFilter(Map<Class<? extends Exception>, DeviceError> errors) {
        this.errors = Map.copyOf(errors);
    }

    @Override
    public ServerResponse filter(ServerRequest request, HandlerFunction<ServerResponse> next) throws Exception {
        try {
            return next.handle(request);
        } catch (Exception exception) {
            DeviceError error = errors.get(exception.getClass());
            if (error == null) {
                throw exception;
            }
            return ServerResponse.status(error.status()).body(DeviceErrorResponse.from(error));
        }
    }
}
