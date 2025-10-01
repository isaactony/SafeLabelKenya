package com.safelabel.repository;

import com.safelabel.model.ComplianceCheck;
import com.safelabel.model.enums.ComplianceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplianceCheckRepository extends JpaRepository<ComplianceCheck, Long> {
    
    List<ComplianceCheck> findByProductId(Long productId);
    
    List<ComplianceCheck> findByProductIdOrderByCreatedAtDesc(Long productId);
    
    Optional<ComplianceCheck> findByCheckIdentifier(String checkIdentifier);
    
    List<ComplianceCheck> findByOverallStatus(ComplianceStatus status);
    
    @Query("SELECT cc FROM ComplianceCheck cc WHERE cc.product.user.id = :userId")
    List<ComplianceCheck> findByUserId(@Param("userId") Long userId);
    
    @Query("SELECT cc FROM ComplianceCheck cc WHERE cc.criticalIssues > 0")
    List<ComplianceCheck> findWithCriticalIssues();
}

