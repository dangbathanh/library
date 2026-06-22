package com.project.library.auth.internal.service.impl;

import com.fasterxml.uuid.Generators;
import com.project.library.auth.dto.request.LoginRequest;
import com.project.library.auth.dto.request.LogoutRequest;
import com.project.library.auth.dto.request.RefreshRequest;
import com.project.library.auth.dto.response.LoginResponse;
import com.project.library.auth.dto.response.RefreshResponse;
import com.project.library.auth.internal.entity.UserSession;
import com.project.library.auth.internal.repository.UserSessionRepository;
import com.project.library.auth.internal.service.AuthService;
import com.project.library.core.config.JwtConfig;
import com.project.library.core.crypto.TokenGenerator;
import com.project.library.core.crypto.TokenHasher;
import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import com.project.library.user.api.UserService;
import com.project.library.user.api.dto.UserCredentials;
import com.project.library.user.internal.security.UserPrincipal;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtConfig jwtConfig;
    private final UserSessionRepository userSessionRepository;
    private final TokenHasher tokenHasher;
    private final TokenGenerator tokenGenerator;
    private final UserService userService;

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.username(), loginRequest.password())
        );
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        UserCredentials userCredentials = principal.userCredentials();
        UUID jti = Generators.timeBasedEpochGenerator().generate();
        Instant now = Instant.now();
        String username = userCredentials.username();
        UUID userId = userCredentials.id();
        Set<String> roles = userCredentials.roles();
        String accessToken = tokenGenerator.generateAccessToken(username,userId, roles, now);
        String refreshToken = tokenGenerator.generateRefreshToken(username, userId, jti, now);
        createAndSaveUserSession(userId, jti, refreshToken, null, now);

        return new LoginResponse(
                accessToken,
                refreshToken
        );
    }

    @Transactional
    @Override
    public RefreshResponse refresh(RefreshRequest refreshRequest) {
        Claims claims = tokenGenerator.parseRefreshToken(refreshRequest.refreshToken());
        UUID jti = UUID.fromString(claims.getId());

        UserSession session = userSessionRepository
                .findById(jti)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));

        if (session.getRevokedAt() != null) {
            throw new AppException(ErrorCode.TOKEN_REUSE_DETECTION);
        }
        if (!Objects.equals(tokenHasher.hash(refreshRequest.refreshToken()), session.getRefreshTokenHash())) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        session.setRevokedAt(Instant.now());
        userSessionRepository.save(session);

        UserCredentials userCredentials = userService.getCredentialsById(session.getUserId());

        UUID newJti = Generators.timeBasedEpochGenerator().generate();
        Instant now = Instant.now();
        String username = userCredentials.username();
        UUID userId = userCredentials.id();
        Set<String> roles = userCredentials.roles();
        String accessToken = tokenGenerator.generateAccessToken(username, userId, roles, now);
        String refreshToken = tokenGenerator.generateRefreshToken(username, userId, newJti, now);
        createAndSaveUserSession(userId, newJti, refreshToken, jti, now);
        return new RefreshResponse(
                accessToken,
                refreshToken
        );
    }

    @Override
    public void logout(LogoutRequest logoutRequest) {
        Claims claims = tokenGenerator.parseRefreshToken(logoutRequest.refreshToken());
        UUID jti = UUID.fromString(claims.getId());
        UserSession session = userSessionRepository.findById(jti)
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        session.setRevokedAt(Instant.now());
        userSessionRepository.save(session);
    }

    private void createAndSaveUserSession(UUID userId, UUID jti, String refreshToken, UUID parentId, Instant now){
        Instant rtExpiry = now.plus(jwtConfig.getRefreshTokenDays(), ChronoUnit.DAYS);
        UserSession userSession = new UserSession();
        userSession.setId(jti);
        userSession.setUserId(userId);
        userSession.setRefreshTokenHash(tokenHasher.hash(refreshToken));
        userSession.setParentId(parentId);
        userSession.setExpiresAt(rtExpiry);
        userSession.setRevokedAt(null);
        userSessionRepository.save(userSession);
    }
}
