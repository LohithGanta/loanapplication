package com.example.demo.dto;

public class LoanResponseDTO {
    
    // Eligibility Results
    private String eligibilityStatus;
    private String riskLevel;
    
    // Financial Metrics
    private double foir;
    private double netIncome;
    private double emergencyFundMonths;
    private double savingsRatio;
    
    // EMI Details
    private double monthlyEMI;
    private double totalInterest;
    private double totalRepayment;
    
    // Financial Health
    private int financialHealthScore;
    private String scoreClassification;
    private String recommendations;
    private double recommendedLoanAmount;
    private String systemRecommendation;
    private double safeScenarioLoanAmount;
    private double safeScenarioEMI;
    private double safeScenarioFOIR;
    private double balancedScenarioLoanAmount;
    private double balancedScenarioEMI;
    private double balancedScenarioFOIR;
    private double riskyScenarioLoanAmount;
    private double riskyScenarioEMI;
    private double riskyScenarioFOIR;

    public LoanResponseDTO() {}

    // Getters and Setters
    public String getEligibilityStatus() { return eligibilityStatus; }
    public void setEligibilityStatus(String eligibilityStatus) { this.eligibilityStatus = eligibilityStatus; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public double getFoir() { return foir; }
    public void setFoir(double foir) { this.foir = foir; }

    public double getNetIncome() { return netIncome; }
    public void setNetIncome(double netIncome) { this.netIncome = netIncome; }

    public double getEmergencyFundMonths() { return emergencyFundMonths; }
    public void setEmergencyFundMonths(double emergencyFundMonths) { this.emergencyFundMonths = emergencyFundMonths; }

    public double getSavingsRatio() { return savingsRatio; }
    public void setSavingsRatio(double savingsRatio) { this.savingsRatio = savingsRatio; }

    public double getMonthlyEMI() { return monthlyEMI; }
    public void setMonthlyEMI(double monthlyEMI) { this.monthlyEMI = monthlyEMI; }

    public double getTotalInterest() { return totalInterest; }
    public void setTotalInterest(double totalInterest) { this.totalInterest = totalInterest; }

    public double getTotalRepayment() { return totalRepayment; }
    public void setTotalRepayment(double totalRepayment) { this.totalRepayment = totalRepayment; }

    public int getFinancialHealthScore() { return financialHealthScore; }
    public void setFinancialHealthScore(int financialHealthScore) { this.financialHealthScore = financialHealthScore; }

    public String getScoreClassification() { return scoreClassification; }
    public void setScoreClassification(String scoreClassification) { this.scoreClassification = scoreClassification; }

    public String getRecommendations() { return recommendations; }
    public void setRecommendations(String recommendations) { this.recommendations = recommendations; }

    public double getRecommendedLoanAmount() { return recommendedLoanAmount; }
    public void setRecommendedLoanAmount(double recommendedLoanAmount) { this.recommendedLoanAmount = recommendedLoanAmount; }
    public String getSystemRecommendation() { return systemRecommendation; }
    public void setSystemRecommendation(String systemRecommendation) { this.systemRecommendation = systemRecommendation; }
    public double getSafeScenarioLoanAmount() { return safeScenarioLoanAmount; }
    public void setSafeScenarioLoanAmount(double safeScenarioLoanAmount) { this.safeScenarioLoanAmount = safeScenarioLoanAmount; }
    public double getSafeScenarioEMI() { return safeScenarioEMI; }
    public void setSafeScenarioEMI(double safeScenarioEMI) { this.safeScenarioEMI = safeScenarioEMI; }
    public double getSafeScenarioFOIR() { return safeScenarioFOIR; }
    public void setSafeScenarioFOIR(double safeScenarioFOIR) { this.safeScenarioFOIR = safeScenarioFOIR; }
    public double getBalancedScenarioLoanAmount() { return balancedScenarioLoanAmount; }
    public void setBalancedScenarioLoanAmount(double balancedScenarioLoanAmount) { this.balancedScenarioLoanAmount = balancedScenarioLoanAmount; }
    public double getBalancedScenarioEMI() { return balancedScenarioEMI; }
    public void setBalancedScenarioEMI(double balancedScenarioEMI) { this.balancedScenarioEMI = balancedScenarioEMI; }
    public double getBalancedScenarioFOIR() { return balancedScenarioFOIR; }
    public void setBalancedScenarioFOIR(double balancedScenarioFOIR) { this.balancedScenarioFOIR = balancedScenarioFOIR; }
    public double getRiskyScenarioLoanAmount() { return riskyScenarioLoanAmount; }
    public void setRiskyScenarioLoanAmount(double riskyScenarioLoanAmount) { this.riskyScenarioLoanAmount = riskyScenarioLoanAmount; }
    public double getRiskyScenarioEMI() { return riskyScenarioEMI; }
    public void setRiskyScenarioEMI(double riskyScenarioEMI) { this.riskyScenarioEMI = riskyScenarioEMI; }
    public double getRiskyScenarioFOIR() { return riskyScenarioFOIR; }
    public void setRiskyScenarioFOIR(double riskyScenarioFOIR) { this.riskyScenarioFOIR = riskyScenarioFOIR; }
}
