package com.carmarketplace.user.mapper;

import com.carmarketplace.user.dto.UserProfileResponse;
import com.carmarketplace.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserProfileResponse toProfileResponse(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getAvatarUrl(),
                user.getPhone(),
                user.getLocation(),
                user.getBio(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}

