package com.payouts.auth.dto;

import com.payouts.auth.model.User;

public record UserResponse(
        Long id,
        String username,
        String email,
        String role,
        Long company,
        boolean isSelfEmployed
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCompany() != null ? user.getCompany().getId() : null,
                user.isSelfEmployed()
        );
    }
}
