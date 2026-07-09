package com.payouts.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CompanyRegisterRequest(
        @NotBlank String companyName,
        @NotBlank @Pattern(regexp = "^\\d{12}$", message = "bin must be exactly 12 digits") String bin,
        @NotBlank String requisites,
        @NotBlank String username,
        @NotBlank @Email String email,
        @NotBlank String password
) {}
