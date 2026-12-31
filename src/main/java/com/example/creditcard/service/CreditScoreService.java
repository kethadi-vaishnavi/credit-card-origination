package com.example.creditcard.service;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
@Service
public class CreditScoreService {
    private static final BigDecimal HIGH = new BigDecimal("200000");
    private static final BigDecimal MID = new BigDecimal("50000");
    public int calculate(BigDecimal salary, int existingCards, Integer existingScore) {
        if (existingScore != null) return existingScore;
        if (existingCards >= 2) return 300;
        if (salary.compareTo(HIGH) > 0) return 500;
        if (salary.compareTo(MID) >= 0) return 150;
        return 50;
    }
}
