package com.test.userauthservice.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Authentication response returned after successful login or registration")
public record AuthenticationResponse(

        @Schema(
                description = "JWT access token used to access protected APIs",
                example = "eyJhbGciOiJIUzI1NiJ9..."
        )
        String accessToken,

        @Schema(
                description = "Authentication scheme",
                example = "Bearer"
        )
        String tokenType,

        @Schema(
                description = "Access token expiration time (UTC)"
        )
        LocalDateTime accessTokenExpiresAt,

        @Schema(
                description = "Authenticated user information"
        )
        UserSummaryResponse user

) {
}
