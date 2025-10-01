package com.safelabel.dto.response;

import com.safelabel.model.enums.Jurisdiction;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class ProductResponse {
    
    private Long id;
    
    private String name;
    
    private String description;
    
    private String category;
    
    private String brand;
    
    private String manufacturerName;
    
    private String manufacturerAddress;
    
    private String manufacturerCountry;
    
    private String netWeight;
    
    private String netWeightUnit;
    
    private String storageInstructions;
    
    private String batchNumber;
    
    private LocalDate productionDate;
    
    private LocalDate expiryDate;
    
    private Integer shelfLifeDays;
    
    private Set<Jurisdiction> targetJurisdictions;
    
    private List<String> claims;
    
    private Boolean containsGMO;
    
    private Boolean isImported;
    
    private List<IngredientResponse> ingredients;
    
    private NutritionFactResponse nutritionFact;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}

