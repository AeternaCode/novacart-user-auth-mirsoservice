package com.test.userauthservice.auth.service.impl;

import com.test.userauthservice.auth.entity.RefreshToken;
import com.test.userauthservice.auth.repository.RefreshTokenRepository;
import com.test.userauthservice.auth.service.IRefreshToken;
import com.test.userauthservice.common.exception.custom_exception.ResourceNotFoundException;
import com.test.userauthservice.common.utils.SecurityUtils;
import com.test.userauthservice.user.entity.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements IRefreshToken {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtServiceImpl jwtService;
    private final SecurityUtils securityUtils;

    @Override
    public RefreshToken createRefreshToken(Users user) {
        String refreshToken = jwtService.generateRefreshToken(user);
        RefreshToken hashedRefreshtoken = buildRefreshToken(refreshToken, user);
        hashedRefreshtoken.setToken(securityUtils.hash(refreshToken));
        refreshTokenRepository.save(hashedRefreshtoken);
        return buildRefreshToken(refreshToken, user);
    }

    @Override
    public RefreshToken verifyRefreshToken(String token) {
        return refreshTokenRepository.findByTokenAndDeletedAtIsNullAndRevokedIsFalse(securityUtils.hash(token))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Refresh token is invalid.",
                        "REFRESH_TOKEN_NOT_FOUND")
                );
    }

    @Override
    public void revokeRefreshToken(RefreshToken hashedToken) {
        hashedToken.setRevoked(true);
        refreshTokenRepository.save(hashedToken);
    }

    @Override
    public RefreshToken rotateRefreshToken(RefreshToken oldRefreshTokenHashed) {
           revokeRefreshToken(oldRefreshTokenHashed);
            return createRefreshToken(oldRefreshTokenHashed.getUser());
    }

    private RefreshToken buildRefreshToken(String refreshToken, Users user) {
        return RefreshToken.builder()
                .token(refreshToken)
                .user(user)
                .expiresAt(jwtService.getTokenExpiry(refreshToken).atZone(ZoneId.systemDefault()).toLocalDateTime())
                .revoked(false)
                .build();
    }

}
