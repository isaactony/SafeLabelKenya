package com.safelabel.dto.response;

import com.safelabel.model.enums.ComplianceStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ComplianceCheckResponse {
    
    private Long id;
    
    private String checkIdentifier;
    
    private ComplianceStatus overallStatus;
    
    private Integer totalIssuesFound;
    
    private Integer criticalIssues;
    
    private Integer highIssues;
    
    private Integer mediumIssues;
    
    private Integer lowIssues;
    
    private Double complianceScore;
    
    private String summary;
    
    private Long productId;
    
    private String productName;
    
    private List<ComplianceIssueResponse> issues;
    
    private LocalDateTime createdAt;
}

