package com.example.creditcard.api.dto;

import com.example.creditcard.model.ApplicationStatus;
import com.example.creditcard.model.CardTier;
import java.math.BigDecimal;

public record ApplicationResponse(Long applicationId, ApplicationStatus status, Long cardId,
                                  CardTier cardTier, BigDecimal creditLimit, String rejectionReason) {}
