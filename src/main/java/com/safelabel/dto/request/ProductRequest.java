package com.safelabel.dto.request;

import com.safelabel.model.enums.Jurisdiction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
public class ProductRequest {
    
    @NotBlank(message = "Product name is required")
    private String name;
    
    private String description;
    
    private String category;
    
    private String brand;
    
    @NotBlank(message = "Manufacturer name is required")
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
    
    @NotEmpty(message = "At least one target jurisdiction is required")
    private Set<Jurisdiction> targetJurisdictions;
    
    private List<String> claims;
    
    private Boolean containsGMO = false;
    
    private Boolean isImported = false;
    
    private List<IngredientRequest> ingredients;
    
    private NutritionFactRequest nutritionFact;
}

