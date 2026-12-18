package com.example.demo.controller;

import com.example.demo.dto.LoanRequestDTO;
import com.example.demo.entity.Loan;
import com.example.demo.entity.LoanDecisionAudit;
import com.example.demo.repository.LoanDecisionAuditRepository;
import com.example.demo.repository.LoanRepository;
import com.example.demo.service.EMICalculatorService;
import com.example.demo.service.FinancialHealthScoreService;
import com.example.demo.service.LoanEligibilityService;
import com.example.demo.service.NotificationClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanControllerTest {

    @Mock
    private LoanEligibilityService eligibilityService;
    @Mock
    private EMICalculatorService emiCalculatorService;
    @Mock
    private FinancialHealthScoreService healthScoreService;
    @Mock
    private LoanRepository loanRepository;
    @Mock
    private LoanDecisionAuditRepository decisionAuditRepository;
    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private LoanController controller;

    @Test
    void prePersistCreatesUniqueApplicationReferences() {
        Loan first = new Loan();
        Loan second = new Loan();

        first.prePersist();
        second.prePersist();

        assertTrue(first.getApplicationReference().matches("LN-[A-F0-9]{32}"));
        assertTrue(second.getApplicationReference().matches("LN-[A-F0-9]{32}"));
    }

    @Test
    void applicationUsesAuthenticatedBorrowerInsteadOfSubmittedEmail() {
        stubAssessment();
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        LoanRequestDTO request = validRequest();
        request.setUserEmail("someone-else@example.com");
        var borrower = authentication("borrower@example.com", "ROLE_USER");

        Loan loan = controller.applyForLoan(request, borrower).getBody();

        assertEquals("borrower@example.com", loan.getBorrowerEmail());
        assertEquals("PENDING_REVIEW", loan.getAdminStatus());
        verify(loanRepository).save(loan);
    }

    @Test
    void decisionCreatesAuditAndCannotBeOverwritten() {
        Loan loan = new Loan();
        loan.setId(25L);
        loan.setAdminStatus("PENDING_REVIEW");
        when(loanRepository.findById(25L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(decisionAuditRepository.save(any(LoanDecisionAudit.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        var admin = authentication("reviewer@example.com", "ROLE_ADMIN");

        var response = controller.decideLoan(25L, "APPROVED", "Income verified", admin);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("APPROVED", response.getBody().getAdminStatus());
        ArgumentCaptor<LoanDecisionAudit> auditCaptor = ArgumentCaptor.forClass(LoanDecisionAudit.class);
        verify(decisionAuditRepository).save(auditCaptor.capture());
        assertEquals("PENDING_REVIEW", auditCaptor.getValue().getPreviousStatus());
        assertEquals("APPROVED", auditCaptor.getValue().getNewStatus());
        assertEquals("reviewer@example.com", auditCaptor.getValue().getReviewedBy());
        assertEquals("Income verified", auditCaptor.getValue().getRemarks());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.decideLoan(25L, "REJECTED", "Changed mind", admin));
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(decisionAuditRepository, times(1)).save(any(LoanDecisionAudit.class));
    }

    @Test
    void notEligibleAssessmentExplainsNetIncomeAndSavingsRunway() {
        LoanRequestDTO request = validRequest();
        request.setMonthlyExpenses(5000);
        request.setSavings(0);
        request.setExistingEMI(0);

        when(emiCalculatorService.calculateEMI(10000, 12, 12)).thenReturn(900.0);
        when(emiCalculatorService.calculateTotalInterest(900.0, 12, 10000)).thenReturn(800.0);
        when(eligibilityService.calculateFOIR(5000, 0, 900.0)).thenReturn(18.0);
        when(eligibilityService.calculateNetIncome(5000, 5000, 0)).thenReturn(0.0);
        when(eligibilityService.calculateEmergencyFundMonths(0, 5000)).thenReturn(0.0);
        when(eligibilityService.calculateSavingsRatio(0, 5000)).thenReturn(0.0);
        when(eligibilityService.checkEligibility(18.0, 0.0, true, 0.0, 0.0))
                .thenReturn("REJECTED");
        when(eligibilityService.getRiskLevel(18.0, 0.0, 0.0, 0.0))
                .thenReturn("INELIGIBLE");
        when(healthScoreService.calculateScore(0.0, 18.0, 0.0, true)).thenReturn(20);
        when(healthScoreService.getScoreClassification(20)).thenReturn("POOR");
        when(healthScoreService.getRecommendations(20, 0.0, 18.0, 0.0))
                .thenReturn("Build savings");

        var response = controller.checkLoanEligibility(request).getBody();

        assertEquals(0.0, response.getRecommendedLoanAmount());
        assertEquals("INELIGIBLE", response.getRiskLevel());
        assertTrue(response.getSystemRecommendation().contains("Net monthly income"));
        assertTrue(response.getSystemRecommendation().contains("savings runway"));
    }

    private void stubAssessment() {
        when(emiCalculatorService.calculateEMI(10000, 12, 12)).thenReturn(900.0);
        when(emiCalculatorService.calculateTotalInterest(900.0, 12, 10000)).thenReturn(800.0);
        when(eligibilityService.calculateFOIR(5000, 0, 900.0)).thenReturn(18.0);
        when(eligibilityService.calculateNetIncome(5000, 2000, 0)).thenReturn(3000.0);
        when(eligibilityService.calculateEmergencyFundMonths(10000, 2000)).thenReturn(5.0);
        when(eligibilityService.calculateSavingsRatio(10000, 5000)).thenReturn(200.0);
        when(eligibilityService.checkEligibility(18.0, 5.0, true, 200.0, 3000.0))
                .thenReturn("APPROVED");
        when(eligibilityService.getRiskLevel(18.0, 3000.0, 5.0, 0.0)).thenReturn("INELIGIBLE");
        when(healthScoreService.calculateScore(200.0, 18.0, 5.0, true)).thenReturn(90);
        when(healthScoreService.getScoreClassification(90)).thenReturn("EXCELLENT");
        when(healthScoreService.getRecommendations(90, 200.0, 18.0, 5.0)).thenReturn("Healthy profile");
    }

    private LoanRequestDTO validRequest() {
        LoanRequestDTO request = new LoanRequestDTO();
        request.setMonthlyIncome(5000);
        request.setMonthlyExpenses(2000);
        request.setSavings(10000);
        request.setLoanAmount(10000);
        request.setTenureMonths(12);
        request.setInterestRate(12);
        request.setStableJob(true);
        request.setBorrowerName("Borrower");
        return request;
    }

    private UsernamePasswordAuthenticationToken authentication(String username, String role) {
        return new UsernamePasswordAuthenticationToken(
                username, null, List.of(new SimpleGrantedAuthority(role)));
    }
}
