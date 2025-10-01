package com.safelabel.repository;

import com.safelabel.model.Label;
import com.safelabel.model.enums.ComplianceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LabelRepository extends JpaRepository<Label, Long> {
    
    List<Label> findByProductId(Long productId);
    
    List<Label> findByProductIdOrderByCreatedAtDesc(Long productId);
    
    Optional<Label> findByProductIdAndVersion(Long productId, String version);
    
    List<Label> findByStatus(ComplianceStatus status);
    
    List<Label> findByApprovedTrue();
    
    List<Label> findByApprovedFalse();
    
    List<Label> findByRequiresFrontOfPackWarningTrue();
}

