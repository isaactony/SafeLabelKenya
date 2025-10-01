package com.safelabel.repository;

import com.safelabel.model.ComplianceIssue;
import com.safelabel.model.enums.IssueSeverity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplianceIssueRepository extends JpaRepository<ComplianceIssue, Long> {
    
    List<ComplianceIssue> findByComplianceCheckId(Long complianceCheckId);
    
    List<ComplianceIssue> findBySeverity(IssueSeverity severity);
    
    List<ComplianceIssue> findByResolvedFalse();
    
    List<ComplianceIssue> findByComplianceCheckIdAndResolvedFalse(Long complianceCheckId);
    
    List<ComplianceIssue> findByComplianceCheckIdAndSeverity(Long complianceCheckId, IssueSeverity severity);
}

