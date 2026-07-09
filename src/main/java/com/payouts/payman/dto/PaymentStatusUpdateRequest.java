package com.payouts.payman.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PaymentStatusUpdateRequest(
        @NotNull @Pattern(regexp = "^(pending|processing|paid|failed)$") String status,
        String notes
) {
}
