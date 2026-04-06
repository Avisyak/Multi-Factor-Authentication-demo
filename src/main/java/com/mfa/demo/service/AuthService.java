package com.mfa.demo.service;

import com.mfa.demo.dto.request.LoginRequest;
import com.mfa.demo.dto.request.RefreshTokenRequest;
import com.mfa.demo.dto.request.RegisterRequest;
import com.mfa.demo.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(String username);
}
