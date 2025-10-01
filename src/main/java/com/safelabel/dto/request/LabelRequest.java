package com.safelabel.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LabelRequest {
    
    @NotNull(message = "Product ID is required")
    private Long productId;
    
    @NotBlank(message = "Version is required")
    private String version;
    
    private String frontPanelContent;
    
    private String backPanelContent;
    
    private Long templateId;
    
    private String templateName;
}

