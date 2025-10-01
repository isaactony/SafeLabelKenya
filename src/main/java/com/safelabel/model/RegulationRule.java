package com.safelabel.model;

import com.safelabel.model.enums.IssueSeverity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "regulation_rules")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class RegulationRule extends BaseEntity {
    
    @Column(nullable = false)
    private String ruleKey;
    
    @Column(nullable = false, length = 1000)
    private String ruleDescription;
    
    @Column(nullable = false)
    private String fieldToCheck;
    
    @Column(nullable = false)
    private String validationType;
    
    @Column(length = 2000)
    private String validationExpression;
    
    @Enumerated(EnumType.STRING)
    private IssueSeverity severity = IssueSeverity.MEDIUM;
    
    @Column(length = 1000)
    private String suggestedFix;
    
    @Column(nullable = false)
    private Boolean enabled = true;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "regulation_id", nullable = false)
    private Regulation regulation;
}

