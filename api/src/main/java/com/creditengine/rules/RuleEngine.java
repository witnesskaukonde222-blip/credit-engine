package com.creditengine.rules;

import com.creditengine.domain.LoanApplication;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class RuleEngine {

    private final List<HardRule> rules;

    public RuleEngine(List<HardRule> rules) {
        this.rules = rules.stream()
                .sorted(Comparator.comparingInt(HardRule::salience).reversed())
                .toList();
    }

    public RuleResult evaluate(LoanApplication application) {
        List<String> reasons = new ArrayList<>();
        List<RuleResult.RuleOutcome> outcomes = new ArrayList<>();
        boolean hardDecline = false;

        for (HardRule rule : rules) {
            boolean passed = rule.passes(application);
            outcomes.add(new RuleResult.RuleOutcome(rule.code(), passed));
            if (!passed) {
                reasons.add(rule.code());
                if (rule.salience() >= 90) {
                    hardDecline = true;
                }
            }
        }

        return new RuleResult(hardDecline, reasons, outcomes);
    }
}
