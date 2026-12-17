package com.test.userauthservice.auth.service.impl;

import com.test.userauthservice.auth.dto.request.LoginRequest;
import com.test.userauthservice.auth.dto.request.RegisterRequest;
import com.test.userauthservice.auth.dto.response.AuthenticationResponse;
import com.test.userauthservice.auth.dto.response.RegistrationResponse;
import com.test.userauthservice.auth.entity.RefreshToken;
import com.test.userauthservice.auth.mapper.AuthenticationMapper;
import com.test.userauthservice.auth.security.CustomUserDetails;
import com.test.userauthservice.auth.service.IAuthentication;
import com.test.userauthservice.common.dto.ApiResponse;
import com.test.userauthservice.common.exception.custom_exception.EmailNotVerifiedException;
import com.test.userauthservice.common.exception.custom_exception.InvalidTokenException;
import com.test.userauthservice.common.exception.custom_exception.PasswordMismatchException;
import com.test.userauthservice.common.exception.custom_exception.ResourceNotFoundException;
import com.test.userauthservice.common.internalUserService.impl.InternalUserServiceImpl;
import com.test.userauthservice.common.repository.IRoles;
import com.test.userauthservice.common.utils.ENUMS.RoleType;
import com.test.userauthservice.common.utils.ENUMS.UserStatus;
import com.test.userauthservice.common.entity.Roles;
import com.test.userauthservice.user.entity.Users;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationServiceImpl implements IAuthentication {

    private final AuthenticationManager authenticationManager;
    private final InternalUserServiceImpl internalUserService;
    private final PasswordEncoder passwordEncoder;
    private final JwtServiceImpl jwtService;
    private final IRoles roleRepository;
    private final RefreshTokenServiceImpl refreshTokenService;
    private static final String TOKEN_TYPE = "Bearer";

    @Override
    @Transactional
    public ApiResponse<RegistrationResponse> register(RegisterRequest registerRequest) {
        log.info("Register request with email: {}", registerRequest.email());
        if (!registerRequest.password().equals(registerRequest.confirmPassword())) {
            throw new PasswordMismatchException("Password and confirm password do not match.", "PASSWORD_MISMATCH");
        }
        String encodedPassword = passwordEncoder.encode(registerRequest.password());
        Users user = AuthenticationMapper.toUserEntity(registerRequest, encodedPassword);
        // We are doing this here because later we might introduce Google sign in  Their email is already verified If we use a mapper to set all
        // these then we have to change mapper accordingly But if the service decide we can just extract this method and call accordingly whether
        // it is a Google sign in email password or anything else
        user.setStatus(UserStatus.PENDING_EMAIL_VERIFICATION);
        user.setEmailVerified(false);
        user.setPhoneVerified(false);
        Roles role = roleRepository.findByName(RoleType.ROLE_USER)
                .orElseThrow(() -> new ResourceNotFoundException("Role Not Found", "ROLE_USER_NOT_FOUND"));
        user.setRole(role);

        Users savedUser = internalUserService.createUserForAuthentication(user);

        return ApiResponse.<RegistrationResponse>builder()
                .data(new RegistrationResponse(savedUser.getEmailVerified(), AuthenticationMapper.toUserSummary(savedUser)))
                .message("User registered successfully. Email verification pending")
                .success(true)
                .build();
    }

    @Override
    @Transactional
    public ApiResponse<AuthenticationResponse> login(LoginRequest loginRequest, HttpServletResponse servletResponse) {
        Authentication authentication =  authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.email(),
                        loginRequest.password()
                ));
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        Users user = customUserDetails != null ? customUserDetails.user() : null;

        if (user != null ) {
            if (!user.getEmailVerified()) {
                throw new EmailNotVerifiedException("Email not verified", "EMAIL_NOT_VERIFIED");
            }
            String accessToken = jwtService.generateAccessToken(user);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
            AuthenticationResponse response = buildAuthenticationResponse(user, accessToken);

            int duration = (int)Duration.between(LocalDateTime.now(),refreshToken.getExpiresAt()).toSeconds();
            servletResponse.addCookie(updateCookieHeader(refreshToken.getToken(),duration));
            return ApiResponse.<AuthenticationResponse>builder()
                    .data(response)
                    .message("Login successful.")
                    .success(true)
                    .build();
        }
        throw new ResourceNotFoundException("User not found", "USER_NOT_FOUND");
    }

    private AuthenticationResponse buildAuthenticationResponse(Users savedUser, String accessToken) {
        return new AuthenticationResponse(
                accessToken,
                TOKEN_TYPE,
                jwtService.getTokenExpiry(accessToken),
                AuthenticationMapper.toUserSummary(savedUser)
        );
    }

    @Override
    @Transactional
    public ApiResponse<AuthenticationResponse> refreshToken(String refreshToken, HttpServletResponse servletResponse) {
        // 0. Verify token signature
        if(!jwtService.isRefreshTokenValid(refreshToken)){
            throw new InvalidTokenException("Invalid refresh token","REFRESH_TOKEN_INVALID");
        }

        // 1. Verify refresh token
        RefreshToken oldRefreshTokenHashed = refreshTokenService.verifyRefreshToken(refreshToken);

        Users requestUser = oldRefreshTokenHashed.getUser();

        if(requestUser.getEmailVerified() == null || !requestUser.getEmailVerified()){
            throw new EmailNotVerifiedException("Email not verified", "EMAIL_NOT_VERIFIED");
        }
        if(requestUser.getStatus() == null || requestUser.getStatus() != UserStatus.ACTIVE){
            throw new InvalidTokenException("User is not active", "USER_NOT_ACTIVE");
        }

        // 2. Rotate refresh token
        RefreshToken newRefreshToken = refreshTokenService.rotateRefreshToken(oldRefreshTokenHashed);

        // 3. Get user
        Users user = newRefreshToken.getUser();

        // 4. Generate new access token
        String accessToken = jwtService.generateAccessToken(user);

        // 5. Build response
        AuthenticationResponse response = buildAuthenticationResponse(
                        user,
                        accessToken
                );
        int duration = (int)Duration.between(LocalDateTime.now(),newRefreshToken.getExpiresAt()).toSeconds();
        servletResponse.addCookie(updateCookieHeader(newRefreshToken.getToken(),duration));

        return ApiResponse.<AuthenticationResponse>builder()
                .success(true)
                .message("Access token refreshed successfully.")
                .data(response)
                .build();
    }

    @Override
    @Transactional
    public ApiResponse<Void> logout(String refreshToken,  HttpServletResponse servletResponse) {
        // 1. Verify refresh token
        if(!jwtService.isRefreshTokenValid(refreshToken)){
            throw new InvalidTokenException("Invalid refresh token","REFRESH_TOKEN_INVALID");
        }
        // verify the Refresh Token is in DB
        RefreshToken hashedRefreshToken = refreshTokenService.verifyRefreshToken(refreshToken);
        // revoke the refresh token
        refreshTokenService.revokeRefreshToken(hashedRefreshToken);
        servletResponse.addCookie(updateCookieHeader("",0));

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Logged out successfully.")
                .build();
    }

    private Cookie updateCookieHeader(String token,int duration) {
        Cookie cookie = new Cookie("refreshToken",token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // TODO: make it true for production
        cookie.setPath("/api/v1/auth");
        cookie.setMaxAge(duration);
        cookie.setAttribute("SameSite", "Lax");
        return cookie;
    }

}
