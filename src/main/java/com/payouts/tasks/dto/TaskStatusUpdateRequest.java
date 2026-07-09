package com.payouts.tasks.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record TaskStatusUpdateRequest(
        @NotNull @Pattern(regexp = "^(open|in_progress|done|cancelled)$") String status
) {
}
