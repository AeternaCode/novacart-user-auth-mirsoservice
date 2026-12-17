package com.test.userauthservice.auth.service;

import com.test.userauthservice.common.utils.ENUMS.TokenType;
import com.test.userauthservice.user.entity.Users;
import java.time.LocalDateTime;

public interface IJwt {
    String generateAccessToken(Users user);

    String generateRefreshToken(Users user);

    String extractUsername(String token);

    boolean isAccessTokenValid(String token);

    boolean isRefreshTokenValid(String token);

    TokenType extractTokenType(String token);

    LocalDateTime getTokenExpiry(String token);
}
