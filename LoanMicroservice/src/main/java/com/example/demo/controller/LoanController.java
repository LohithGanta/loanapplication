package com.example.demo.controller;

import com.example.demo.dto.LoanRequestDTO;
import com.example.demo.dto.LoanResponseDTO;
import com.example.demo.entity.Loan;
import com.example.demo.entity.LoanDecisionAudit;
import com.example.demo.repository.LoanDecisionAuditRepository;
import com.example.demo.repository.LoanRepository;
import com.example.demo.service.EMICalculatorService;
import com.example.demo.service.FinancialHealthScoreService;
import com.example.demo.service.LoanEligibilityService;
import com.example.demo.service.NotificationClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/loan")
public class LoanController {

    private final LoanEligibilityService eligibilityService;
    private final EMICalculatorService emiCalculatorService;
    private final FinancialHealthScoreService healthScoreService;
    private final LoanRepository loanRepository;
    private final LoanDecisionAuditRepository decisionAuditRepository;
    private final NotificationClient notificationClient;

    public LoanController(LoanEligibilityService eligibilityService,
                         EMICalculatorService emiCalculatorService,
                         FinancialHealthScoreService healthScoreService,
                         LoanRepository loanRepository,
                         LoanDecisionAuditRepository decisionAuditRepository,
                         NotificationClient notificationClient) {
        this.eligibilityService = eligibilityService;
        this.emiCalculatorService = emiCalculatorService;
        this.healthScoreService = healthScoreService;
        this.loanRepository = loanRepository;
        this.decisionAuditRepository = decisionAuditRepository;
        this.notificationClient = notificationClient;
    }
    @PostMapping("/check-eligibility")
    public ResponseEntity<LoanResponseDTO> checkLoanEligibility(@RequestBody LoanRequestDTO request) {
        validateRequest(request);
        return ResponseEntity.ok(calculateAssessment(request));
    }

    @PostMapping("/apply")
    public ResponseEntity<Loan> applyForLoan(
            @RequestBody LoanRequestDTO request,
            Authentication authentication) {
        validateRequest(request);
        LoanResponseDTO assessment = calculateAssessment(request);
        Loan loan = createLoan(request, assessment);
        loan.setBorrowerEmail(authentication.getName());
        loan.setAdminStatus("PENDING_REVIEW");
        Loan savedLoan = loanRepository.save(loan);
        notificationClient.notifySubmitted(savedLoan);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedLoan);
    }

    @PutMapping("/{id}/decision")
    @Transactional
    public ResponseEntity<Loan> decideLoan(
            @PathVariable("id") Long id,
            @RequestParam("status") String status,
            @RequestParam(value = "remarks", required = false) String remarks,
            Authentication authentication) {
        String decision = status.trim().toUpperCase(Locale.ROOT);
        if (!decision.equals("APPROVED") && !decision.equals("REJECTED")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be APPROVED or REJECTED");
        }
        if (remarks != null && remarks.length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Remarks must not exceed 2000 characters");
        }

        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan application not found"));
        String previousStatus = loan.getAdminStatus() == null ? "PENDING_REVIEW" : loan.getAdminStatus();
        if (!"PENDING_REVIEW".equals(previousStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only applications pending review can receive a decision");
        }
        LocalDateTime reviewedAt = LocalDateTime.now();
        loan.setAdminStatus(decision);
        loan.setAdminRemarks(remarks == null || remarks.isBlank() ? null : remarks.trim());
        loan.setReviewedAt(reviewedAt);
        Loan savedLoan = loanRepository.save(loan);

        LoanDecisionAudit audit = new LoanDecisionAudit();
        audit.setLoanId(id);
        audit.setPreviousStatus(previousStatus);
        audit.setNewStatus(decision);
        audit.setRemarks(loan.getAdminRemarks());
        audit.setReviewedBy(authentication.getName());
        audit.setReviewedAt(reviewedAt);
        decisionAuditRepository.save(audit);
        notificationClient.notifyDecision(savedLoan);
        return ResponseEntity.ok(savedLoan);
    }

    private void validateRequest(LoanRequestDTO request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Loan request is required");
        }
        double maximum = 100_000_000;
        double[] numericFields = {
                request.getMonthlyIncome(),
                request.getMonthlyExpenses(),
                request.getExistingEMI(),
                request.getSavings(),
                request.getLoanAmount(),
                request.getTenureMonths(),
                request.getInterestRate()
        };
        for (double value : numericFields) {
            if (!Double.isFinite(value) || value < 0 || value > maximum) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Numeric fields must be between 0 and 100000000");
            }
        }
        if (request.getMonthlyIncome() <= 0 || request.getLoanAmount() <= 0
                || request.getTenureMonths() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Monthly income, loan amount, and tenure must be greater than zero");
        }
        if (request.getMonthlyExpenses() > request.getMonthlyIncome() && request.getSavings() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Savings must be positive when monthly expenses exceed income");
        }
    }

    private LoanResponseDTO calculateAssessment(LoanRequestDTO request) {
        LoanResponseDTO response = new LoanResponseDTO();

        double emi = emiCalculatorService.calculateEMI(request.getLoanAmount(), request.getInterestRate(), request.getTenureMonths());
        response.setMonthlyEMI(emi);

        double totalInterest = emiCalculatorService.calculateTotalInterest(emi, request.getTenureMonths(), request.getLoanAmount());
        response.setTotalInterest(totalInterest);
        response.setTotalRepayment(emi * request.getTenureMonths());

        double foir = eligibilityService.calculateFOIR(request.getMonthlyIncome(), request.getExistingEMI(), emi);
        response.setFoir(foir);

        double netIncome = eligibilityService.calculateNetIncome(request.getMonthlyIncome(), request.getMonthlyExpenses(), request.getExistingEMI());
        response.setNetIncome(netIncome);

        double emergencyFundMonths = eligibilityService.calculateEmergencyFundMonths(request.getSavings(), request.getMonthlyExpenses());
        response.setEmergencyFundMonths(emergencyFundMonths);

        double savingsRatio = eligibilityService.calculateSavingsRatio(request.getSavings(), request.getMonthlyIncome());
        response.setSavingsRatio(savingsRatio);

        String eligibility = eligibilityService.checkEligibility(foir, emergencyFundMonths, request.isStableJob(), savingsRatio);
        response.setEligibilityStatus(eligibility);

        String riskLevel = eligibilityService.getRiskLevel(foir);
        response.setRiskLevel(riskLevel);

        int score = healthScoreService.calculateScore(savingsRatio, foir, emergencyFundMonths, request.isStableJob());
        response.setFinancialHealthScore(score);

        String classification = healthScoreService.getScoreClassification(score);
        response.setScoreClassification(classification);

        String recommendations = healthScoreService.getRecommendations(score, savingsRatio, foir, emergencyFundMonths);
        response.setRecommendations(recommendations);
        return response;
    }

    private Loan createLoan(LoanRequestDTO request, LoanResponseDTO response) {
        Loan loan = new Loan();
        loan.setBorrowerName(request.getBorrowerName());
        loan.setLoanAmount(BigDecimal.valueOf(request.getLoanAmount()));
        loan.setTenureMonths(request.getTenureMonths());
        loan.setInterestRate(request.getInterestRate());
        loan.setEmploymentType(request.getEmploymentType());
        loan.setEligibilityStatus(response.getEligibilityStatus());
        loan.setRiskLevel(response.getRiskLevel());
        loan.setFoir(response.getFoir());
        loan.setMonthlyEMI(response.getMonthlyEMI());
        loan.setTotalInterest(response.getTotalInterest());
        loan.setTotalRepayment(response.getTotalRepayment());
        loan.setFinancialHealthScore(response.getFinancialHealthScore());
        loan.setScoreClassification(response.getScoreClassification());
        return loan;
    }

    @GetMapping("/calculate-emi")
    public ResponseEntity<?> calculateEMI(
            @RequestParam("principal") double principal,
            @RequestParam("rate") double rate,
            @RequestParam("months") int months) {
        double emi = emiCalculatorService.calculateEMI(principal, rate, months);
        double totalInterest = emiCalculatorService.calculateTotalInterest(emi, months, principal);
        double totalRepayment = emiCalculatorService.calculateTotalRepayment(emi, months);
        return ResponseEntity.ok(new java.util.HashMap<String, Object>() {{
            put("monthlyEMI", emi);
            put("totalInterest", totalInterest);
            put("totalRepayment", totalRepayment);
        }});
    }

    // Get all loan applications (for admin)
    @GetMapping("/all")
    public ResponseEntity<List<Loan>> getAllLoans() {
        return ResponseEntity.ok(loanRepository.findAll());
    }

    // Get loan history by user email
    @GetMapping("/history")
    public ResponseEntity<List<Loan>> getLoanHistory(Authentication authentication) {
        return ResponseEntity.ok(loanRepository.findByBorrowerEmail(authentication.getName()));
    }

    @GetMapping("/{id}/audit")
    public ResponseEntity<List<LoanDecisionAudit>> getDecisionAudit(@PathVariable("id") Long id) {
        if (!loanRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan application not found");
        }
        return ResponseEntity.ok(decisionAuditRepository.findByLoanIdOrderByReviewedAtDescIdDesc(id));
    }
}
