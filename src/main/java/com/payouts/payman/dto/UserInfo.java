package com.payouts.payman.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Mirrors the UserInfo payload returned by auth-service's /api/auth/me/ endpoint.
 * Jackson is configured with SNAKE_CASE naming, so "is_self_employed" maps to isSelfEmployed.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserInfo(
        Long id,
        String username,
        String email,
        String role,
        Long company,
        boolean isSelfEmployed
) {
    public boolean isAdmin() {
        return "admin".equals(role);
    }
}
