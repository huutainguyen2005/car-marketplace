package com.carmarketplace.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(
        @Size(max = 255, message = "Full name must not exceed 255 characters")
        String fullName,

        @Size(max = 50, message = "Phone number must not exceed 50 characters")
        String phone,

        @Size(max = 255, message = "Location must not exceed 255 characters")
        String location,

        @Size(max = 2000, message = "Bio must not exceed 2000 characters")
        String bio,

        @Size(max = 1000, message = "Avatar URL must not exceed 1000 characters")
        String avatarUrl
) {
}

