package com.carmarketplace.user.service;

import com.carmarketplace.common.exception.ResourceNotFoundException;
import com.carmarketplace.user.dto.UpdateUserProfileRequest;
import com.carmarketplace.user.dto.UserProfileResponse;
import com.carmarketplace.user.entity.User;
import com.carmarketplace.user.entity.UserRole;
import com.carmarketplace.user.entity.UserStatus;
import com.carmarketplace.user.mapper.UserMapper;
import com.carmarketplace.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserProvisioningService userProvisioningService;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(UUID userId) {
        User user = getUserById(userId);
        return userMapper.toProfileResponse(user);
    }

    @Transactional
    public UserProfileResponse updateCurrentUserProfile(UUID userId, UpdateUserProfileRequest request) {
        User user = getUserById(userId);
        if (request.fullName() != null) {
            user.setFullName(trimToNull(request.fullName()));
        }
        if (request.phone() != null) {
            user.setPhone(trimToNull(request.phone()));
        }
        if (request.location() != null) {
            user.setLocation(trimToNull(request.location()));
        }
        if (request.bio() != null) {
            user.setBio(trimToNull(request.bio()));
        }
        if (request.avatarUrl() != null) {
            user.setAvatarUrl(trimToNull(request.avatarUrl()));
        }
        User saved = userRepository.save(user);
        return userMapper.toProfileResponse(saved);
    }

    @Transactional
    public void syncFromClerkWebhook(String clerkUserId, String email, String fullName, String avatarUrl) {
        User user = userRepository.findByClerkUserId(clerkUserId).orElse(null);
        if (user == null) {
            try {
                user = userProvisioningService.findOrProvision(clerkUserId);
            } catch (DataIntegrityViolationException ex) {
                user = userRepository.findByClerkUserId(clerkUserId).orElseThrow(() -> ex);
            }
        }
        if (user.getRole() == null) {
            user.setRole(UserRole.USER);
        }
        if (user.getStatus() == null) {
            user.setStatus(UserStatus.ACTIVE);
        }
        if (email != null) {
            user.setEmail(email);
        }
        if (fullName != null) {
            user.setFullName(fullName);
        }
        if (avatarUrl != null) {
            user.setAvatarUrl(avatarUrl);
        }
        userRepository.save(user);
    }

    @Transactional
    public void markDeletedByClerkUserId(String clerkUserId) {
        userRepository.findByClerkUserId(clerkUserId).ifPresent(user -> {
            user.setStatus(UserStatus.DELETED);
            userRepository.save(user);
        });
    }

    private User getUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private String trimToNull(String value) {
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

