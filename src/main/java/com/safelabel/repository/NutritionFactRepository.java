package com.safelabel.repository;

import com.safelabel.model.NutritionFact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NutritionFactRepository extends JpaRepository<NutritionFact, Long> {
    
    Optional<NutritionFact> findByProductId(Long productId);
    
    void deleteByProductId(Long productId);
}

