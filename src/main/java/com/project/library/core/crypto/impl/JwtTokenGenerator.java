package com.project.library.core.crypto.impl;

import com.project.library.core.config.JwtConfig;
import com.project.library.core.crypto.TokenGenerator;
import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtTokenGenerator implements TokenGenerator {
    private final JwtConfig jwtConfig;
    private final Key key;
    @Override
    public String generateAccessToken(String username, UUID userId, Set<String> roles, Instant now) {
        Instant expiry = now.plus(jwtConfig.getAccessTokenMinutes(), ChronoUnit.MINUTES);
        String jti = UUID.randomUUID().toString();
        return Jwts.builder()
                .subject(username)
                .id(jti)
                .claim("userID", userId.toString())
                .claim("roles", roles)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(key)
                .compact();
    }

    @Override
    public String generateRefreshToken(String username, UUID userId, UUID jti, Instant now) {
        Instant expiry = now.plus(jwtConfig.getRefreshTokenDays(), ChronoUnit.DAYS);
        return Jwts.builder()
                .subject(username)
                .id(jti.toString())
                .claim("userId", userId.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(key)
                .compact();
    }

    @Override
    public Claims parseRefreshToken(String refreshToken) {
        try {
            return Jwts.parser()
                    .verifyWith((SecretKey) key)
                    .build()
                    .parseSignedClaims(refreshToken)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new AppException(ErrorCode.TOKEN_EXPIRED);
        } catch (JwtException e){
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
    }
}
