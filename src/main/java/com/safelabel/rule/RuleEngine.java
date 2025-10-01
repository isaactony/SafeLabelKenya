package com.safelabel.rule;

import com.safelabel.model.ComplianceCheck;
import com.safelabel.model.Product;

public interface RuleEngine {
    ComplianceCheck run(Product product);
}


