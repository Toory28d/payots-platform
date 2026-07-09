package com.payouts.submission.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Mirrors the payload returned by auth-service's /api/auth/me/ endpoint.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserInfo {
    private Long id;
    private String username;
    private String email;
    private String role;
    private Long company;

    @JsonProperty("is_self_employed")
    private boolean selfEmployed;
}
