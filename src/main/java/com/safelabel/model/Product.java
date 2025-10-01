package com.safelabel.model;

import com.safelabel.model.enums.Jurisdiction;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "products")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Product extends BaseEntity {
    
    @Column(nullable = false)
    private String name;
    
    @Column(length = 2000)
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
    
    @ElementCollection
    @CollectionTable(name = "product_jurisdictions", joinColumns = @JoinColumn(name = "product_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "jurisdiction")
    private Set<Jurisdiction> targetJurisdictions = new HashSet<>();
    
    @ElementCollection
    @CollectionTable(name = "product_claims", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "claim")
    private List<String> claims = new ArrayList<>();
    
    private Boolean containsGMO = false;
    
    private Boolean isImported = false;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Ingredient> ingredients = new ArrayList<>();
    
    @OneToOne(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private NutritionFact nutritionFact;
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    private List<Label> labels = new ArrayList<>();
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    private List<ComplianceCheck> complianceChecks = new ArrayList<>();
}

