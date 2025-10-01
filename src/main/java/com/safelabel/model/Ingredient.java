package com.safelabel.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ingredients")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Ingredient extends BaseEntity {
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private Double percentage;
    
    private Integer displayOrder;
    
    private Boolean isAllergen = false;
    
    private Boolean isAdditive = false;
    
    private String additiveCode;
    
    private Boolean isCompound = false;
    
    @Column(length = 1000)
    private String compoundIngredients;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
}

