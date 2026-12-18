package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Locale;
import jakarta.persistence.*;

@Entity
@Table(name = "loans")
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 35)
    private String applicationReference;

    private String borrowerName;
    private String borrowerEmail;
    private BigDecimal loanAmount;
    private Integer tenureMonths;
    private Double interestRate;
    private String employmentType;

    // Result fields
    private String eligibilityStatus;
    private String riskLevel;
    private Double foir;
    private Double monthlyEMI;
    private Double totalInterest;
    private Double totalRepayment;
    private Integer financialHealthScore;
    private String scoreClassification;
    private Double monthlyIncome;
    private Double monthlyExpenses;
    private Double existingEMI;
    private Double savings;
    private Boolean stableJob;
    private Double netIncome;
    private Double emergencyFundMonths;
    private Double savingsRatio;
    private Double recommendedLoanAmount;
    private String systemRecommendation;
    private Double safeScenarioLoanAmount;
    private Double safeScenarioEMI;
    private Double safeScenarioFOIR;
    private Double balancedScenarioLoanAmount;
    private Double balancedScenarioEMI;
    private Double balancedScenarioFOIR;
    private Double riskyScenarioLoanAmount;
    private Double riskyScenarioEMI;
    private Double riskyScenarioFOIR;

    private LocalDateTime appliedAt;
    private String adminStatus = "PENDING_REVIEW";
    @Column(length = 2000)
    private String adminRemarks;
    private LocalDateTime reviewedAt;

    @PrePersist
    public void prePersist() {
        this.appliedAt = LocalDateTime.now();
        if (applicationReference == null || applicationReference.isBlank()) {
            applicationReference = "LN-" + UUID.randomUUID().toString()
                    .replace("-", "").toUpperCase(Locale.ROOT);
        }
    }

    public Loan() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getApplicationReference() { return applicationReference; }
    public void setApplicationReference(String applicationReference) { this.applicationReference = applicationReference; }
    public String getBorrowerName() { return borrowerName; }
    public void setBorrowerName(String borrowerName) { this.borrowerName = borrowerName; }
    public String getBorrowerEmail() { return borrowerEmail; }
    public void setBorrowerEmail(String borrowerEmail) { this.borrowerEmail = borrowerEmail; }
    public BigDecimal getLoanAmount() { return loanAmount; }
    public void setLoanAmount(BigDecimal loanAmount) { this.loanAmount = loanAmount; }
    public Integer getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }
    public Double getInterestRate() { return interestRate; }
    public void setInterestRate(Double interestRate) { this.interestRate = interestRate; }
    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }
    public String getEligibilityStatus() { return eligibilityStatus; }
    public void setEligibilityStatus(String eligibilityStatus) { this.eligibilityStatus = eligibilityStatus; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public Double getFoir() { return foir; }
    public void setFoir(Double foir) { this.foir = foir; }
    public Double getMonthlyEMI() { return monthlyEMI; }
    public void setMonthlyEMI(Double monthlyEMI) { this.monthlyEMI = monthlyEMI; }
    public Double getTotalInterest() { return totalInterest; }
    public void setTotalInterest(Double totalInterest) { this.totalInterest = totalInterest; }
    public Double getTotalRepayment() { return totalRepayment; }
    public void setTotalRepayment(Double totalRepayment) { this.totalRepayment = totalRepayment; }
    public Integer getFinancialHealthScore() { return financialHealthScore; }
    public void setFinancialHealthScore(Integer financialHealthScore) { this.financialHealthScore = financialHealthScore; }
    public String getScoreClassification() { return scoreClassification; }
    public void setScoreClassification(String scoreClassification) { this.scoreClassification = scoreClassification; }
    public Double getMonthlyIncome() { return monthlyIncome; }
    public void setMonthlyIncome(Double monthlyIncome) { this.monthlyIncome = monthlyIncome; }
    public Double getMonthlyExpenses() { return monthlyExpenses; }
    public void setMonthlyExpenses(Double monthlyExpenses) { this.monthlyExpenses = monthlyExpenses; }
    public Double getExistingEMI() { return existingEMI; }
    public void setExistingEMI(Double existingEMI) { this.existingEMI = existingEMI; }
    public Double getSavings() { return savings; }
    public void setSavings(Double savings) { this.savings = savings; }
    public Boolean getStableJob() { return stableJob; }
    public void setStableJob(Boolean stableJob) { this.stableJob = stableJob; }
    public Double getNetIncome() { return netIncome; }
    public void setNetIncome(Double netIncome) { this.netIncome = netIncome; }
    public Double getEmergencyFundMonths() { return emergencyFundMonths; }
    public void setEmergencyFundMonths(Double emergencyFundMonths) { this.emergencyFundMonths = emergencyFundMonths; }
    public Double getSavingsRatio() { return savingsRatio; }
    public void setSavingsRatio(Double savingsRatio) { this.savingsRatio = savingsRatio; }
    public Double getRecommendedLoanAmount() { return recommendedLoanAmount; }
    public void setRecommendedLoanAmount(Double recommendedLoanAmount) { this.recommendedLoanAmount = recommendedLoanAmount; }
    public String getSystemRecommendation() { return systemRecommendation; }
    public void setSystemRecommendation(String systemRecommendation) { this.systemRecommendation = systemRecommendation; }
    public Double getSafeScenarioLoanAmount() { return safeScenarioLoanAmount; }
    public void setSafeScenarioLoanAmount(Double safeScenarioLoanAmount) { this.safeScenarioLoanAmount = safeScenarioLoanAmount; }
    public Double getSafeScenarioEMI() { return safeScenarioEMI; }
    public void setSafeScenarioEMI(Double safeScenarioEMI) { this.safeScenarioEMI = safeScenarioEMI; }
    public Double getSafeScenarioFOIR() { return safeScenarioFOIR; }
    public void setSafeScenarioFOIR(Double safeScenarioFOIR) { this.safeScenarioFOIR = safeScenarioFOIR; }
    public Double getBalancedScenarioLoanAmount() { return balancedScenarioLoanAmount; }
    public void setBalancedScenarioLoanAmount(Double balancedScenarioLoanAmount) { this.balancedScenarioLoanAmount = balancedScenarioLoanAmount; }
    public Double getBalancedScenarioEMI() { return balancedScenarioEMI; }
    public void setBalancedScenarioEMI(Double balancedScenarioEMI) { this.balancedScenarioEMI = balancedScenarioEMI; }
    public Double getBalancedScenarioFOIR() { return balancedScenarioFOIR; }
    public void setBalancedScenarioFOIR(Double balancedScenarioFOIR) { this.balancedScenarioFOIR = balancedScenarioFOIR; }
    public Double getRiskyScenarioLoanAmount() { return riskyScenarioLoanAmount; }
    public void setRiskyScenarioLoanAmount(Double riskyScenarioLoanAmount) { this.riskyScenarioLoanAmount = riskyScenarioLoanAmount; }
    public Double getRiskyScenarioEMI() { return riskyScenarioEMI; }
    public void setRiskyScenarioEMI(Double riskyScenarioEMI) { this.riskyScenarioEMI = riskyScenarioEMI; }
    public Double getRiskyScenarioFOIR() { return riskyScenarioFOIR; }
    public void setRiskyScenarioFOIR(Double riskyScenarioFOIR) { this.riskyScenarioFOIR = riskyScenarioFOIR; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }
    public String getAdminStatus() { return adminStatus; }
    public void setAdminStatus(String adminStatus) { this.adminStatus = adminStatus; }
    public String getAdminRemarks() { return adminRemarks; }
    public void setAdminRemarks(String adminRemarks) { this.adminRemarks = adminRemarks; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
}
