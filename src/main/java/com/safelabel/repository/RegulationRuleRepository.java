package com.safelabel.repository;

import com.safelabel.model.RegulationRule;
import com.safelabel.model.enums.IssueSeverity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegulationRuleRepository extends JpaRepository<RegulationRule, Long> {
    
    Optional<RegulationRule> findByRuleKey(String ruleKey);
    
    List<RegulationRule> findByRegulationId(Long regulationId);
    
    List<RegulationRule> findBySeverity(IssueSeverity severity);
    
    List<RegulationRule> findByEnabledTrue();
    
    List<RegulationRule> findByRegulationIdAndEnabledTrue(Long regulationId);
    
    List<RegulationRule> findByFieldToCheck(String fieldToCheck);
}

