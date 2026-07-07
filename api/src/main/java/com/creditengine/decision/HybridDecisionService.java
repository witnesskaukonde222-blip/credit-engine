package com.creditengine.decision;

import com.creditengine.domain.DecisionOutcome;
import com.creditengine.domain.FeatureVector;
import com.creditengine.domain.LoanApplication;
import com.creditengine.rules.RuleEngine;
import com.creditengine.rules.RuleResult;
import com.creditengine.scoring.FeatureComputer;
import com.creditengine.scoring.Scorer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Three-layer decisioning: hard rules short-circuit first, then the
 * statistical model produces a score, then soft thresholds turn that
 * score into approve / decline / refer. Mirrors the layered design in
 * the original implementation plan section 7.4.
 */
@Service
public class HybridDecisionService {

    private final RuleEngine ruleEngine;
    private final FeatureComputer featureComputer;
    private final Scorer scorer;

    @Value("${credit-engine.scoring.decline-threshold}")
    private int declineThreshold;

    @Value("${credit-engine.scoring.refer-threshold}")
    private int referThreshold;

    public HybridDecisionService(RuleEngine ruleEngine, FeatureComputer featureComputer, Scorer scorer) {
        this.ruleEngine = ruleEngine;
        this.featureComputer = featureComputer;
        this.scorer = scorer;
    }

    public DecisionResult decide(LoanApplication application) {
        long start = System.nanoTime();

        RuleResult rules = ruleEngine.evaluate(application);

        if (rules.hardDecline()) {
            long elapsed = (System.nanoTime() - start) / 1_000_000;
            return new DecisionResult(
                    application.id(), DecisionOutcome.DECLINE, 0, 1.0,
                    "rules-only", rules.reasons(), elapsed);
        }

        FeatureVector features = featureComputer.compute(application.customerId());
        double pd = scorer.probabilityOfDefault(features);
        int score = scorer.toScore(pd);

        List<String> reasons = new ArrayList<>(rules.reasons());
        DecisionOutcome outcome;

        if (score < declineThreshold) {
            outcome = DecisionOutcome.DECLINE;
            reasons.add("LOW_SCORE");
        } else if (score < referThreshold) {
            outcome = DecisionOutcome.REFER;
            reasons.add("BORDERLINE_SCORE");
        } else {
            outcome = DecisionOutcome.APPROVE;
        }

        long elapsed = (System.nanoTime() - start) / 1_000_000;
        return new DecisionResult(
                application.id(), outcome, score, pd, scorer.modelVersion(), reasons, elapsed);
    }
}
