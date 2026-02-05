package com.spaisingtech.authservice.service;

import com.spaisingtech.authservice.entity.User;

import java.util.List;

public interface JwtService {

    String generateAccessToken(User user, List<String> roles);
}
