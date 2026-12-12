package com.test.userauthservice.common.utils;

import com.test.userauthservice.auth.security.CustomUserDetails;
import com.test.userauthservice.user.entity.Users;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
@RequiredArgsConstructor
@Slf4j
public class SecurityUtils {

    public Users getAuthenticatedUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        log.debug("Authentication object is {}", authentication);
        CustomUserDetails customUserDetails = authentication !=null ?(CustomUserDetails) authentication.getPrincipal() : null;
        log.debug("CustomUserDetails object is {}", customUserDetails);
        return customUserDetails != null ? customUserDetails.getUser() : null;
    }

    public String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
