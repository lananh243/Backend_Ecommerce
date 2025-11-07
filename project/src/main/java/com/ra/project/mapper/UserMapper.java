package com.ra.project.mapper;

import com.ra.project.dto.response.AuthResponse;
import com.ra.project.entity.User;

public class UserMapper {
    public static AuthResponse toAuthResponse(User user) {
        if (user == null) return null;

        return AuthResponse.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .avatarUrl(user.getAvatarUrl())
                .gender(user.getGender())
                .role(user.getRole() != null ? user.getRole().getRoleName() : "ROLE_USER")
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
