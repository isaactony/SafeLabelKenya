package com.safelabel.repository;

import com.safelabel.model.Regulation;
import com.safelabel.model.enums.Jurisdiction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegulationRepository extends JpaRepository<Regulation, Long> {
    
    Optional<Regulation> findByCode(String code);
    
    List<Regulation> findByJurisdiction(Jurisdiction jurisdiction);
    
    List<Regulation> findByCategory(String category);
    
    List<Regulation> findByJurisdictionAndCategory(Jurisdiction jurisdiction, String category);
    
    List<Regulation> findByMandatoryTrue();
    
    List<Regulation> findByActiveTrue();
}

