package com.example.demo.repository;

import com.example.demo.entity.LoanDecisionAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanDecisionAuditRepository extends JpaRepository<LoanDecisionAudit, Long> {
    List<LoanDecisionAudit> findByLoanIdOrderByReviewedAtDescIdDesc(Long loanId);
}
