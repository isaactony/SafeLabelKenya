package com.safelabel.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IngredientRequest {
    
    @NotBlank(message = "Ingredient name is required")
    private String name;
    
    @NotNull(message = "Percentage is required")
    private Double percentage;
    
    private Integer displayOrder;
    
    private Boolean isAllergen = false;
    
    private Boolean isAdditive = false;
    
    private String additiveCode;
    
    private Boolean isCompound = false;
    
    private String compoundIngredients;
}

