package com.carmarketplace.user.dto;

import com.carmarketplace.user.entity.UserRole;
import com.carmarketplace.user.entity.UserStatus;

import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String email,
        String fullName,
        String avatarUrl,
        String phone,
        String location,
        String bio,
        UserRole role,
        UserStatus status,
        Instant createdAt
) {
}

