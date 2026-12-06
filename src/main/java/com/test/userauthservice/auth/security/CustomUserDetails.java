package com.test.userauthservice.auth.security;

import com.test.userauthservice.common.utils.ENUMS.UserStatus;
import com.test.userauthservice.user.entity.Users;
import lombok.Data;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Data
public class CustomUserDetails implements UserDetails {

    private final Users user;

    public CustomUserDetails(Users user){
        this.user = user;
    }


    @Override
    @NullMarked
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = user.getRole().getName().name();
        String authority = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return List.of(new SimpleGrantedAuthority(authority));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    @NullMarked
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isEnabled() {
        return  user.getStatus() == UserStatus.ACTIVE ||
                user.getStatus() == UserStatus.PENDING_EMAIL_VERIFICATION;
    }

    @Override
    public boolean isAccountNonLocked() {
        return user.getStatus() != UserStatus.BLOCKED;
    }
}
