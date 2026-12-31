package com.example.creditcard.service;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CreditScoreServiceTest {
    private final CreditScoreService service = new CreditScoreService();
    @Test void returnsExistingScoreWhenAvailable() { assertEquals(150, service.calculate(new BigDecimal("250000"), 0, 150)); }
    @Test void twoOrMoreCardsTakePriorityOverHighSalary() { assertEquals(300, service.calculate(new BigDecimal("250001"), 2, null)); }
    @Test void salaryAboveTwoHundredThousandGetsFiveHundred() { assertEquals(500, service.calculate(new BigDecimal("200000.01"), 0, null)); }
    @Test void salaryBoundariesBelongToMiddleBand() {
        assertEquals(150, service.calculate(new BigDecimal("50000"), 0, null));
        assertEquals(150, service.calculate(new BigDecimal("200000"), 0, null));
    }
    @Test void salaryBelowFiftyThousandGetsFifty() { assertEquals(50, service.calculate(new BigDecimal("49999.99"), 0, null)); }
}
