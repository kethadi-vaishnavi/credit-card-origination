package com.example.creditcard.api.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record ChangePinRequest(@NotBlank @Pattern(regexp = "^[0-9]{16}$") String cardNumber,
        @NotBlank @Pattern(regexp = "^[0-9]{4}$") String initialPin,
        @NotBlank @Size(min = 4, max = 64) String documentNumber,
        @NotBlank @Pattern(regexp = "^[0-9]{4}$") String newPin,
        @NotBlank @Pattern(regexp = "^[0-9]{4}$") String confirmationPin) {}
