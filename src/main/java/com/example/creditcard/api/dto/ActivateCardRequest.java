package com.example.creditcard.api.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;

public record ActivateCardRequest(@NotNull @Pattern(regexp = "^[0-9]{4}$", message = "PIN must contain exactly 4 digits") String pin) {}
