package com.example.demo.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoanEligibilityServiceTest {

    private final LoanEligibilityService service = new LoanEligibilityService();

    @Test
    void rejectsProfilesWithoutPositiveNetIncome() {
        assertEquals("REJECTED",
                service.checkEligibility(13.3, 5.0, true, 200.0, 0.0));
    }

    @Test
    void rejectsProfilesWithoutSavingsRunway() {
        assertEquals("REJECTED",
                service.checkEligibility(13.3, 0.0, true, 200.0, 3000.0));
    }

    @Test
    void marksIneligibleProfilesAsIneligibleRegardlessOfLowFOIR() {
        assertEquals("INELIGIBLE",
                service.getRiskLevel(13.3, 0.0, 5.0, 1000.0));
        assertEquals("INELIGIBLE",
                service.getRiskLevel(13.3, 3000.0, 0.0, 1000.0));
        assertEquals("INELIGIBLE",
                service.getRiskLevel(13.3, 3000.0, 5.0, 0.0));
    }

    @Test
    void keepsLowFOIRProfilesSafeWhenAllAffordabilityChecksPass() {
        assertEquals("SAFE",
                service.getRiskLevel(13.3, 3000.0, 5.0, 1000.0));
    }
}
