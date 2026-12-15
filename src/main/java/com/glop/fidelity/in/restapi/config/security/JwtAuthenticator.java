package com.glop.fidelity.in.restapi.config.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Component;


@Component
public class JwtAuthenticator {
    private final JwtParser parser;

    public JwtAuthenticator(javax.crypto.SecretKey jwtKey) {
        parser = Jwts.parser().verifyWith(jwtKey).build();
    }

    public AuthenticatedUser authenticate(String token) {
        Claims claims = parser.parseSignedClaims(token).getPayload();
        return AuthenticatedUser.from(claims);
    }
}
