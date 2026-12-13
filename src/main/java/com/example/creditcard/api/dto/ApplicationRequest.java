package com.example.creditcard.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ApplicationRequest(
        @NotBlank @Size(max = 120) String applicantName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 64) String nationalId,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 12, fraction = 2) BigDecimal annualIncome,
        @Min(300) @Max(850) int creditScore) {}
