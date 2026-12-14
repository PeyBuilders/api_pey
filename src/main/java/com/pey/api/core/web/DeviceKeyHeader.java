package com.pey.api.core.web;

import org.springframework.web.servlet.function.ServerRequest;
import java.util.Optional;

public final class DeviceKeyHeader {

    private static final String CONTRACT_HEADER = "X-Maquina-Clave";
    private static final String LEGACY_HEADER = "X-Machine-Key";

    private DeviceKeyHeader() {
    }

    public static String from(ServerRequest request) {
        return Optional.ofNullable(request.headers().firstHeader(CONTRACT_HEADER))
                .orElseGet(() -> request.headers().firstHeader(LEGACY_HEADER));
    }
}
