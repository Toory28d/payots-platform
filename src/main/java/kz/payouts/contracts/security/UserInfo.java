package kz.payouts.contracts.security;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Ответ от auth-сервиса ({@code GET /api/auth/me/}).
 * Аналог middleware.UserInfo из Go-версии.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserInfo(
        Long id,
        String username,
        String email,
        String role,
        @JsonProperty("company") Long companyId,
        @JsonProperty("is_self_employed") boolean selfEmployed
) {
    public boolean isAdmin() {
        return "admin".equals(role);
    }
}
