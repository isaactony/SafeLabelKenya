package com.safelabel.model;

import com.safelabel.model.enums.IssueSeverity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "compliance_issues")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceIssue extends BaseEntity {
    
    @Column(nullable = false)
    private String issueCode;
    
    @Column(nullable = false, length = 1000)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IssueSeverity severity;
    
    private String fieldAffected;
    
    private String currentValue;
    
    @Column(length = 1000)
    private String suggestedFix;
    
    @Column(length = 2000)
    private String regulationCitation;
    
    private Boolean resolved = false;
    
    @Column(length = 1000)
    private String resolutionNotes;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "compliance_check_id", nullable = false)
    private ComplianceCheck complianceCheck;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id")
    private RegulationRule rule;
}

