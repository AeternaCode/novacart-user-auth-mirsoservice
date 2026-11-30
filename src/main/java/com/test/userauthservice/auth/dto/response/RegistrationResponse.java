package com.test.userauthservice.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record RegistrationResponse(

        @Schema(
                description = "Email verification Status"
        )
        boolean isEmailVerified,

        @Schema(
                description = "Authenticated user information"
        )
        UserSummaryResponse user
) {
}
