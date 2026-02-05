package com.spaisingtech.authservice.service;

import com.spaisingtech.authservice.dto.LoginRequest;
import com.spaisingtech.authservice.dto.LoginResponse;
import com.spaisingtech.authservice.dto.RegisterRequest;
import com.spaisingtech.authservice.dto.RegisterResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    LoginResponse refreshToken(String refreshToken);

    void logout(String refreshToken);
}