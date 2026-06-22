package com.project.library.auth.controller;

import com.project.library.auth.dto.request.LoginRequest;
import com.project.library.auth.dto.request.LogoutRequest;
import com.project.library.auth.dto.request.RefreshRequest;
import com.project.library.auth.dto.response.LoginResponse;
import com.project.library.auth.dto.response.RefreshResponse;
import com.project.library.auth.internal.service.AuthService;
import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final MessageService messageService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) {
        LoginResponse loginResponse = authService.login(request);
        String successMessage = messageService.getMessage("auth.login_success");
        return ResponseUtil.success(successMessage, loginResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshResponse>> refresh(
            @RequestBody RefreshRequest request
    ) {
        RefreshResponse refreshResponse = authService.refresh(request);
        String successMessage = messageService.getMessage("auth.refresh_token_success");
        return ResponseUtil.success(successMessage, refreshResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestBody LogoutRequest request
    ) {
        authService.logout(request);
        String successMessage = messageService.getMessage("auth.logout_success");
        return ResponseUtil.success(successMessage, null);
    }
}
