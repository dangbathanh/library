package com.project.library.auth.internal.service;

import com.project.library.auth.dto.request.LoginRequest;
import com.project.library.auth.dto.request.LogoutRequest;
import com.project.library.auth.dto.request.RefreshRequest;
import com.project.library.auth.dto.response.LoginResponse;
import com.project.library.auth.dto.response.RefreshResponse;

public interface AuthService {
    LoginResponse login(LoginRequest loginRequest);
    RefreshResponse refresh(RefreshRequest refreshRequest);
    void logout(LogoutRequest logoutRequest);
}
