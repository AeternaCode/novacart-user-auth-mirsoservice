package com.test.userauthservice.auth.service;

import com.test.userauthservice.auth.dto.request.LoginRequest;
import com.test.userauthservice.auth.dto.request.RegisterRequest;
import com.test.userauthservice.auth.dto.response.AuthenticationResponse;
import com.test.userauthservice.auth.dto.response.RegistrationResponse;
import com.test.userauthservice.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;

public interface IAuthentication {
    ApiResponse<RegistrationResponse> register(RegisterRequest registerRequest);
    ApiResponse<AuthenticationResponse> login(LoginRequest loginRequest, HttpServletResponse servletResponse);
    ApiResponse<AuthenticationResponse> refreshToken(String refreshToken, HttpServletResponse servletResponse);
    ApiResponse<Void> logout(String refreshToken,  HttpServletResponse servletResponse);
}
