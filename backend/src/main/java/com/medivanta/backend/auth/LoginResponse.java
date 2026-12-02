package com.medivanta.backend.auth;

public record LoginResponse(
        String token,
        String tokenType,
        UserResponse user
) {
}