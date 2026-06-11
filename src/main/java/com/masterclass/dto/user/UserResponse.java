package com.masterclass.dto.user;

import com.masterclass.entity.User;
import com.masterclass.entity.UserRole;

public record UserResponse(Long id, String email, String displayName, UserRole role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName(), user.getRole());
    }
}
