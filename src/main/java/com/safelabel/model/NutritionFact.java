package com.safelabel.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "nutrition_facts")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class NutritionFact extends BaseEntity {
    
    @Column(nullable = false)
    private Double servingSize;
    
    private String servingSizeUnit;
    
    private Double energy;
    
    private Double protein;
    
    private Double totalFat;
    
    private Double saturatedFat;
    
    private Double transFat;
    
    private Double carbohydrates;
    
    private Double totalSugars;
    
    private Double addedSugars;
    
    private Double dietaryFiber;
    
    private Double sodium;
    
    private Double calcium;
    
    private Double iron;
    
    private Double vitaminA;
    
    private Double vitaminC;
    
    private Double vitaminD;
    
    private Double potassium;
    
    @Column(length = 1000)
    private String additionalNutrients;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
}

