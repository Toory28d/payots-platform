package kz.payouts.contracts.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateContractRequest(
        @NotNull Long contractorId,
        @NotBlank String subject,
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal amount,
        Long templateId
) {
}
