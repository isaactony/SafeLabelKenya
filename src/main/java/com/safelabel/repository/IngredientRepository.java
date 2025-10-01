package com.safelabel.repository;

import com.safelabel.model.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    
    List<Ingredient> findByProductId(Long productId);
    
    List<Ingredient> findByProductIdOrderByDisplayOrderAsc(Long productId);
    
    List<Ingredient> findByIsAllergenTrue();
    
    List<Ingredient> findByIsAdditiveTrue();
    
    List<Ingredient> findByProductIdAndIsAllergenTrue(Long productId);
}

