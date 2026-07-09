package com.payouts.payman.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentCreateRequest(
        @NotNull @Positive Long contractId,
        @NotNull @Positive Long contractorId,
        @NotNull @Positive BigDecimal amount,
        Long taskId,
        Long submissionId,
        String notes
) {
}
