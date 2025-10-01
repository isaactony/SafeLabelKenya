package com.safelabel.repository;

import com.safelabel.model.LabelTemplate;
import com.safelabel.model.enums.Jurisdiction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LabelTemplateRepository extends JpaRepository<LabelTemplate, Long> {
    
    Optional<LabelTemplate> findByName(String name);
    
    List<LabelTemplate> findByJurisdiction(Jurisdiction jurisdiction);
    
    List<LabelTemplate> findByIsDefaultTrue();
    
    Optional<LabelTemplate> findByJurisdictionAndIsDefaultTrue(Jurisdiction jurisdiction);
    
    List<LabelTemplate> findByActiveTrue();
}

