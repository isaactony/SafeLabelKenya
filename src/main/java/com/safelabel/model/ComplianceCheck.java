package com.safelabel.model;

import com.safelabel.model.enums.ComplianceStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "compliance_checks")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ComplianceCheck extends BaseEntity {
    
    @Column(nullable = false)
    private String checkIdentifier;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComplianceStatus overallStatus;
    
    private Integer totalIssuesFound = 0;
    
    private Integer criticalIssues = 0;
    
    private Integer highIssues = 0;
    
    private Integer mediumIssues = 0;
    
    private Integer lowIssues = 0;
    
    private Double complianceScore;
    
    @Column(length = 2000)
    private String summary;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @OneToMany(mappedBy = "complianceCheck", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ComplianceIssue> issues = new ArrayList<>();
}

