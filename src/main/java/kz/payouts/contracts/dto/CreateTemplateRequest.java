package kz.payouts.contracts.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTemplateRequest(
        @NotBlank String name,
        @NotBlank String bodyTemplate
) {
}
