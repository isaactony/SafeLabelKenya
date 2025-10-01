package com.safelabel.dto.response;

import lombok.Data;

@Data
public class IngredientResponse {
    
    private Long id;
    
    private String name;
    
    private Double percentage;
    
    private Integer displayOrder;
    
    private Boolean isAllergen;
    
    private Boolean isAdditive;
    
    private String additiveCode;
    
    private Boolean isCompound;
    
    private String compoundIngredients;
}

