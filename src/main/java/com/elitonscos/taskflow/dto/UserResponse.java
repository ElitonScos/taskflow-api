package com.elitonscos.taskflow.dto;

import com.elitonscos.taskflow.user.User;

public record UserResponse(Long id, String email, String displayName, String avatarUrl, String role) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getAvatarUrl(),
                user.getRole().name());
    }
}
