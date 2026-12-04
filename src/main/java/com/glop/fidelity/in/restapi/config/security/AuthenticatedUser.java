package com.glop.fidelity.in.restapi.config.security;

import io.jsonwebtoken.Claims;

import java.util.UUID;

public record AuthenticatedUser(String email, UUID userId, UUID clientId, UUID cityId, String role) {
    static AuthenticatedUser from(Claims claims) {
        return new AuthenticatedUser(
                claims.getSubject(),
                uuid(claims, "userId"),
                uuid(claims, "clientId"),
                uuid(claims, "cityId"),
                claims.get("role", String.class)
        );
    }

    private static UUID uuid(Claims claims, String name) {
        String value = claims.get(name, String.class);
        return value == null ? null : UUID.fromString(value);
    }
}
