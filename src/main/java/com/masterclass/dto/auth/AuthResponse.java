package com.masterclass.dto.auth;

import com.masterclass.dto.user.UserResponse;

public record AuthResponse(
        String token,
        String type,
        UserResponse user
) {

    public static AuthResponse of(String token, UserResponse user) {
        return new AuthResponse(token, "Bearer", user);
    }
}
