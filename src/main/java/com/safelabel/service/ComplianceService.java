package com.safelabel.service;

import com.safelabel.dto.response.ComplianceCheckResponse;
import com.safelabel.dto.response.ComplianceIssueResponse;
import com.safelabel.exception.ResourceNotFoundException;
import com.safelabel.model.*;
import com.safelabel.repository.ComplianceCheckRepository;
import com.safelabel.repository.ProductRepository;
import com.safelabel.rule.RuleEngine;
import com.safelabel.rule.impl.KenyaRuleEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComplianceService {

    private final ProductRepository productRepository;
    private final ComplianceCheckRepository complianceCheckRepository;

    private final RuleEngine ruleEngine = new KenyaRuleEngine();

    @Transactional
    public ComplianceCheckResponse runCheck(Long userId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (!product.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Product not found");
        }

        ComplianceCheck check = ruleEngine.run(product);
        check.setProduct(product);
        check = complianceCheckRepository.save(check);
        for (ComplianceIssue issue : check.getIssues()) {
            issue.setComplianceCheck(check);
        }

        return toResponse(check);
    }

    @Transactional(readOnly = true)
    public List<ComplianceCheckResponse> history(Long userId, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (!product.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Product not found");
        }
        return product.getComplianceChecks().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ComplianceCheckResponse toResponse(ComplianceCheck c) {
        ComplianceCheckResponse r = new ComplianceCheckResponse();
        r.setId(c.getId());
        r.setCheckIdentifier(c.getCheckIdentifier());
        r.setOverallStatus(c.getOverallStatus());
        r.setTotalIssuesFound(c.getTotalIssuesFound());
        r.setCriticalIssues(c.getCriticalIssues());
        r.setHighIssues(c.getHighIssues());
        r.setMediumIssues(c.getMediumIssues());
        r.setLowIssues(c.getLowIssues());
        r.setComplianceScore(c.getComplianceScore());
        r.setSummary(c.getSummary());
        r.setProductId(c.getProduct().getId());
        r.setProductName(c.getProduct().getName());
        if (c.getIssues() != null) {
            List<ComplianceIssueResponse> list = c.getIssues().stream().map(i -> {
                ComplianceIssueResponse x = new ComplianceIssueResponse();
                x.setId(i.getId());
                x.setIssueCode(i.getIssueCode());
                x.setDescription(i.getDescription());
                x.setSeverity(i.getSeverity());
                x.setFieldAffected(i.getFieldAffected());
                x.setCurrentValue(i.getCurrentValue());
                x.setSuggestedFix(i.getSuggestedFix());
                x.setRegulationCitation(i.getRegulationCitation());
                x.setResolved(i.getResolved());
                x.setResolutionNotes(i.getResolutionNotes());
                return x;
            }).toList();
            r.setIssues(list);
        }
        r.setCreatedAt(c.getCreatedAt());
        return r;
    }
}


