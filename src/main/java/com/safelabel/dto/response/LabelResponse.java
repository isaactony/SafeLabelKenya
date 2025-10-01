package com.safelabel.dto.response;

import com.safelabel.model.enums.ComplianceStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LabelResponse {
    private Long id;
    private String version;
    private String frontPanelContent;
    private String backPanelContent;
    private String templateName;
    private ComplianceStatus status;
    private Boolean requiresFrontOfPackWarning;
    private Boolean approved;
    private String approvedBy;
    private String reviewComments;
    private String exportedFilePath;
    private Long productId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


