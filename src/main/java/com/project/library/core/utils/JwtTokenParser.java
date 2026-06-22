package com.project.library.core.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtTokenParser {

    private final Key key;

    public Claims parseAllClaims(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public JwtClaims parse(String token) {
        Claims claims = parseAllClaims(token);
        String username = claims.getSubject();
        @SuppressWarnings("unchecked")
        List<String> roleList = claims.get("roles", List.class);
        Set<String> roles = roleList != null ? Set.copyOf(roleList) : Set.of();

        return new JwtClaims(
                username,
                roles,
                UUID.fromString(claims.getId())
        );
    }
}
