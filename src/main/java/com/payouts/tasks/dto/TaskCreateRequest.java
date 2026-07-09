package com.payouts.tasks.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record TaskCreateRequest(
        @NotNull @Size(min = 1, max = 255) String title,
        String description,
        @NotNull @Positive Long contractId,
        @NotNull @Positive Long contractorId,
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal amount,
        Instant deadline
) {
}
