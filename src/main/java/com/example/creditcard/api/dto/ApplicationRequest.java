package com.example.creditcard.api.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ApplicationRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Pattern(regexp = "^[+0-9() -]{7,24}$") String phoneNumber,
        @NotBlank @Pattern(regexp = "^(SALARIED|SELF_EMPLOYED|CONTRACTOR|UNEMPLOYED)$") String employmentType,
        @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal annualSalary,
        @NotBlank @Pattern(regexp = "^(PASSPORT|NATIONAL_ID|DRIVERS_LICENSE)$") String documentType,
        @NotBlank @Size(min = 4, max = 64) @Pattern(regexp = "^[A-Za-z0-9-]+$") String documentNumber,
        @Min(0) int existingCreditCards) {}
