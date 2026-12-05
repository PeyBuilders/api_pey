package com.pey.api.core.security;

import java.util.Set;

public record PublicRoutes(Set<String> paths) {

    public static PublicRoutes of(String... paths) {
        return new PublicRoutes(Set.of(paths));
    }
}
