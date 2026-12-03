package com.carmarketplace.security;

import com.carmarketplace.user.entity.UserRole;
import com.carmarketplace.user.entity.UserStatus;

import java.util.UUID;

public record UserPrincipal(
        UUID id,
        String clerkUserId,
        UserRole role,
        UserStatus status
) {
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }
}

