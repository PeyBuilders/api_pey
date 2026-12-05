package com.pey.api.core.security;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class PublicRouteRegistry {

    private final Set<String> paths;

    public PublicRouteRegistry(List<PublicRoutes> routes) {
        this.paths = routes.stream()
                .flatMap(r -> r.paths().stream())
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean isPublic(String path) {
        return paths.contains(path);
    }

    public String[] all() {
        return paths.toArray(String[]::new);
    }
}
