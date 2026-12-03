package com.carmarketplace.user.controller;

import com.carmarketplace.common.response.ApiResponse;
import com.carmarketplace.security.CurrentUserService;
import com.carmarketplace.user.dto.UpdateUserProfileRequest;
import com.carmarketplace.user.dto.UserProfileResponse;
import com.carmarketplace.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public ApiResponse<UserProfileResponse> getMyProfile() {
        UserProfileResponse profile = userService.getCurrentUserProfile(currentUserService.getCurrentUserId());
        return ApiResponse.ok(profile);
    }

    @PutMapping
    public ApiResponse<UserProfileResponse> updateMyProfile(@Valid @RequestBody UpdateUserProfileRequest request) {
        UserProfileResponse updated = userService.updateCurrentUserProfile(
                currentUserService.getCurrentUserId(),
                request
        );
        return ApiResponse.ok("Profile updated successfully", updated);
    }
}

