package com.safelabel.rule.impl;

import com.safelabel.model.*;
import com.safelabel.model.enums.ComplianceStatus;
import com.safelabel.model.enums.IssueSeverity;
import com.safelabel.rule.RuleEngine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class KenyaRuleEngine implements RuleEngine {

    @Override
    public ComplianceCheck run(Product product) {
        ComplianceCheck check = new ComplianceCheck();
        check.setProduct(product);
        check.setCheckIdentifier("KE-" + System.currentTimeMillis());
        List<ComplianceIssue> issues = new ArrayList<>();

        // Mandatory fields
        mandatoryField(product.getNetWeight(), "netWeight", "DEAS 38:2024", issues);
        mandatoryField(product.getBatchNumber(), "batchNumber", "DEAS 38:2024", issues);
        mandatoryField(product.getStorageInstructions(), "storageInstructions", "DEAS 38:2024", issues);

        // Ingredient order: descending by percentage
        if (product.getIngredients() != null && !product.getIngredients().isEmpty()) {
            List<Ingredient> sorted = product.getIngredients().stream()
                    .sorted(Comparator.comparing(Ingredient::getPercentage, Comparator.nullsLast(Double::compareTo)).reversed())
                    .toList();
            boolean sameOrder = true;
            for (int i = 0; i < product.getIngredients().size(); i++) {
                if (!product.getIngredients().get(i).getName().equals(sorted.get(i).getName())) {
                    sameOrder = false;
                    break;
                }
            }
            if (!sameOrder) {
                ComplianceIssue issue = new ComplianceIssue();
                issue.setIssueCode("ING_ORDER");
                issue.setDescription("Ingredients must be listed in descending order of ingoing weight");
                issue.setSeverity(IssueSeverity.HIGH);
                issue.setFieldAffected("ingredients");
                issue.setSuggestedFix("Reorder ingredients by percentage descending");
                issue.setRegulationCitation("DEAS 38:2024");
                issues.add(issue);
            }
        }

        // Allergen declaration: ensure allergens are present if any ingredient marked
        boolean hasAllergen = product.getIngredients() != null && product.getIngredients().stream().anyMatch(Ingredient::getIsAllergen);
        if (hasAllergen && (product.getClaims() == null || product.getClaims().stream().noneMatch(c -> c.toLowerCase(Locale.ROOT).contains("allergen")))) {
            ComplianceIssue issue = new ComplianceIssue();
            issue.setIssueCode("ALLERGEN_DECL");
            issue.setDescription("Allergens must be clearly declared");
            issue.setSeverity(IssueSeverity.CRITICAL);
            issue.setFieldAffected("claims");
            issue.setSuggestedFix("Add allergen statement: Contains <allergens>");
            issue.setRegulationCitation("DEAS 38:2024");
            issues.add(issue);
        }

        // Front-of-pack warning thresholds (illustrative thresholds)
        if (product.getNutritionFact() != null) {
            NutritionFact nf = product.getNutritionFact();
            boolean needsFoP = false;
            if (nf.getTotalSugars() != null && nf.getTotalSugars() > 10.0) needsFoP = true;
            if (nf.getSodium() != null && nf.getSodium() > 600.0) needsFoP = true;
            if (nf.getTotalFat() != null && nf.getTotalFat() > 17.5) needsFoP = true;
            if (needsFoP) {
                ComplianceIssue issue = new ComplianceIssue();
                issue.setIssueCode("FOP_WARN");
                issue.setDescription("Product requires front-of-pack warning label (high sugar/salt/fat)");
                issue.setSeverity(IssueSeverity.HIGH);
                issue.setFieldAffected("frontOfPack");
                issue.setSuggestedFix("Add required warning badge as per DEAS 1247:2024");
                issue.setRegulationCitation("DEAS 1247:2024");
                issues.add(issue);
            }
        }

        // GMO labeling requirement
        if (Boolean.TRUE.equals(product.getContainsGMO())) {
            ComplianceIssue issue = new ComplianceIssue();
            issue.setIssueCode("GMO_LABEL");
            issue.setDescription("GMO content must be declared on the label");
            issue.setSeverity(IssueSeverity.HIGH);
            issue.setFieldAffected("gmo");
            issue.setSuggestedFix("Add 'Contains GMO' labeling as per Biosafety Regulations 2012");
            issue.setRegulationCitation("Biosafety (Labeling) Regulations 2012");
            issues.add(issue);
        }

        // Nutrition claim validation (example)
        if (product.getClaims() != null && product.getNutritionFact() != null) {
            String lowered = String.join(" ", product.getClaims()).toLowerCase(Locale.ROOT);
            NutritionFact nf = product.getNutritionFact();
            if (lowered.contains("low sugar") && (nf.getTotalSugars() == null || nf.getTotalSugars() > 5.0)) {
                ComplianceIssue issue = new ComplianceIssue();
                issue.setIssueCode("CLAIM_SUGAR");
                issue.setDescription("'Low sugar' claim may violate threshold");
                issue.setSeverity(IssueSeverity.MEDIUM);
                issue.setFieldAffected("claims");
                issue.setSuggestedFix("Remove/adjust claim or reformulate to meet threshold");
                issue.setRegulationCitation("DEAS 38:2024");
                issues.add(issue);
            }
        }

        // Summarize
        int critical = (int) issues.stream().filter(i -> i.getSeverity() == IssueSeverity.CRITICAL).count();
        int high = (int) issues.stream().filter(i -> i.getSeverity() == IssueSeverity.HIGH).count();
        int medium = (int) issues.stream().filter(i -> i.getSeverity() == IssueSeverity.MEDIUM).count();
        int low = (int) issues.stream().filter(i -> i.getSeverity() == IssueSeverity.LOW).count();

        check.setIssues(issues);
        check.setTotalIssuesFound(issues.size());
        check.setCriticalIssues(critical);
        check.setHighIssues(high);
        check.setMediumIssues(medium);
        check.setLowIssues(low);
        check.setOverallStatus(issues.isEmpty() ? ComplianceStatus.COMPLIANT : ComplianceStatus.NON_COMPLIANT);
        check.setComplianceScore(issues.isEmpty() ? 100.0 : Math.max(0, 100.0 - (critical * 30 + high * 20 + medium * 10 + low * 5)));
        check.setSummary(issues.isEmpty() ? "All checks passed" : "Issues found: " + issues.size());

        // Link reverse
        issues.forEach(i -> i.setComplianceCheck(check));

        return check;
    }

    private void mandatoryField(String value, String field, String citation, List<ComplianceIssue> issues) {
        if (value == null || value.isBlank()) {
            ComplianceIssue issue = new ComplianceIssue();
            issue.setIssueCode("MAND_" + field.toUpperCase(Locale.ROOT));
            issue.setDescription("Missing mandatory field: " + field);
            issue.setSeverity(IssueSeverity.HIGH);
            issue.setFieldAffected(field);
            issue.setSuggestedFix("Provide a valid value for '" + field + "'");
            issue.setRegulationCitation(citation);
            issues.add(issue);
        }
    }
}


