package com.safelabel.model;

import com.safelabel.model.enums.Jurisdiction;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "label_templates")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class LabelTemplate extends BaseEntity {
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(length = 2000)
    private String description;
    
    @Enumerated(EnumType.STRING)
    private Jurisdiction jurisdiction;
    
    @Column(length = 5000)
    private String frontPanelLayout;
    
    @Column(length = 5000)
    private String backPanelLayout;
    
    private Boolean includesNutritionTable = true;
    
    private Boolean includesIngredientList = true;
    
    private Boolean includesClaimsSection = true;
    
    private Boolean includesWarningIcons = true;
    
    private Boolean isDefault = false;
    
    @OneToMany(mappedBy = "template")
    private List<Label> labels = new ArrayList<>();
}

