package com.test.userauthservice.auth.controller;

import com.test.userauthservice.auth.dto.response.AuthenticationResponse;
import com.test.userauthservice.auth.dto.request.LoginRequest;
import com.test.userauthservice.auth.dto.request.RegisterRequest;
import com.test.userauthservice.auth.dto.response.RegistrationResponse;
import com.test.userauthservice.auth.service.impl.AuthenticationServiceImpl;
import com.test.userauthservice.common.dto.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationServiceImpl authenticationService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegistrationResponse>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        return ResponseEntity.ok(authenticationService.register(registerRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletResponse servletResponse) {
        return ResponseEntity.ok(authenticationService.login(loginRequest, servletResponse));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> refreshToken(@CookieValue(name = "refreshToken", required = false) String refreshToken, HttpServletResponse servletResponse){
        return ResponseEntity.ok(authenticationService.refreshToken(refreshToken,servletResponse));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout( @CookieValue(name = "refreshToken", required = false) String refreshToken,  HttpServletResponse servletResponse) {
        return ResponseEntity.ok(authenticationService.logout(refreshToken,servletResponse));
    }

}
