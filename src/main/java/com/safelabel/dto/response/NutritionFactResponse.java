package com.safelabel.dto.response;

import lombok.Data;

@Data
public class NutritionFactResponse {
    
    private Long id;
    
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
    
    private String additionalNutrients;
}

