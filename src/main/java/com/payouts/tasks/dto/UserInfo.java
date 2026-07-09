package com.payouts.tasks.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Shape of GET /api/auth/me/ response from auth-service.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserInfo(
        Long id,
        String username,
        String email,
        String role,
        Long company,
        @JsonProperty("is_self_employed") boolean isSelfEmployed
) {
    public boolean isAdmin() {
        return "admin".equals(role);
    }

    public boolean isContractor() {
        return "contractor".equals(role);
    }
}
