package com.creditengine.rules;

import java.util.List;

public record RuleResult(boolean hardDecline, List<String> reasons, List<RuleOutcome> firedRules) {

    public record RuleOutcome(String ruleCode, boolean passed) {
    }
}
