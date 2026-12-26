package com.pinsoul.pinsoul.Model;

public record LoginResponse(
    String role,
    Integer userId,
    String token,
    String tokenType,
    long expiresIn
) {
    public LoginResponse(String role, Integer userId) {
        this(role, userId, null, null, 0);
    }
}
