package com.safelabel.model;

import com.safelabel.model.enums.ComplianceStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "labels")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Label extends BaseEntity {
    
    @Column(nullable = false)
    private String version;
    
    @Column(length = 2000)
    private String frontPanelContent;
    
    @Column(length = 2000)
    private String backPanelContent;
    
    private String templateName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComplianceStatus status = ComplianceStatus.PENDING;
    
    private Boolean requiresFrontOfPackWarning = false;
    
    private Boolean approved = false;
    
    private String approvedBy;
    
    @Column(length = 1000)
    private String reviewComments;
    
    private String exportedFilePath;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private LabelTemplate template;
}

