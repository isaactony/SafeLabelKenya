package com.safelabel.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NutritionFactRequest {
    
    @NotNull(message = "Serving size is required")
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

