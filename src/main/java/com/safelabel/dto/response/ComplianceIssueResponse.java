package com.safelabel.dto.response;

import com.safelabel.model.enums.IssueSeverity;
import lombok.Data;

@Data
public class ComplianceIssueResponse {
    
    private Long id;
    
    private String issueCode;
    
    private String description;
    
    private IssueSeverity severity;
    
    private String fieldAffected;
    
    private String currentValue;
    
    private String suggestedFix;
    
    private String regulationCitation;
    
    private Boolean resolved;
    
    private String resolutionNotes;
}

