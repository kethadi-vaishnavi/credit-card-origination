package com.example.creditcard.api.dto;
import com.example.creditcard.model.ApplicationStatus;
import com.example.creditcard.model.CardTier;
import java.math.BigDecimal;
public record ApplicationResponse(Long applicationId, ApplicationStatus applicationStatus, int creditScore, CardTier cardType,
                                  BigDecimal creditLimit, String maskedCardNumber, String oneTimeCardNumber, String initialPin, String message) {}
