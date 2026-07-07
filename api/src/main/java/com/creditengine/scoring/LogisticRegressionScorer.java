package com.creditengine.scoring;

import com.creditengine.domain.FeatureVector;
import org.apache.commons.math3.linear.ArrayRealVector;
import org.apache.commons.math3.linear.RealVector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * v1 scoring model: logistic regression over 16 behavioral features.
 * Weights below are illustrative placeholders standing in for a model
 * trained offline against historical loan outcomes — see the training
 * pipeline notes in architecture-addendum.md. Swap in real weights by
 * loading a serialized vector from the model_version table at startup.
 */
@Service
public class LogisticRegressionScorer implements Scorer {

    public static final String[] FEATURE_ORDER = {
            "avg_monthly_inflow_usd",
            "inflow_consistency_cv",
            "avg_monthly_balance_usd",
            "min_monthly_balance_usd",
            "inflow_tx_count_per_month",
            "outflow_tx_count_per_month",
            "cash_in_out_ratio",
            "utility_on_time_rate",
            "utility_paid_rate",
            "wallet_age_days",
            "distinct_counterparties_30d",
            "income_source_diversity",
            "days_since_last_inflow",
            "recurring_obligations_usd",
            "has_salary_pattern",
            "savings_growth_rate"
    };

    // Placeholder weights — replace with org.apache.commons.math3.stat.regression
    // output from the offline training job once labeled loan data exists.
    private static final double[] WEIGHTS = {
            0.018,   // avg_monthly_inflow_usd
            -1.40,   // inflow_consistency_cv (higher variance -> higher risk)
            0.012,   // avg_monthly_balance_usd
            0.009,   // min_monthly_balance_usd
            0.04,    // inflow_tx_count_per_month
            -0.02,   // outflow_tx_count_per_month
            0.30,    // cash_in_out_ratio
            2.10,    // utility_on_time_rate
            1.30,    // utility_paid_rate
            0.0009,  // wallet_age_days
            0.06,    // distinct_counterparties_30d
            0.80,    // income_source_diversity
            -0.015,  // days_since_last_inflow
            -0.004,  // recurring_obligations_usd
            0.55,    // has_salary_pattern
            0.70     // savings_growth_rate
    };

    private static final double INTERCEPT = -3.20;

    private final RealVector weights = new ArrayRealVector(WEIGHTS);

    @Value("${credit-engine.scoring.model-version}")
    private String modelVersion;

    @Override
    public double probabilityOfDefault(FeatureVector features) {
        double[] ordered = features.asOrderedArray(FEATURE_ORDER);
        double z = INTERCEPT + weights.dotProduct(new ArrayRealVector(ordered));
        return sigmoid(z);
    }

    @Override
    public int toScore(double probabilityOfDefault) {
        // Maps PD (0..1, higher = riskier) onto a 0-1000 scale (higher = safer)
        double safety = 1.0 - probabilityOfDefault;
        return (int) Math.round(safety * 1000);
    }

    @Override
    public String modelVersion() {
        return modelVersion;
    }

    private static double sigmoid(double z) {
        return 1.0 / (1.0 + Math.exp(z));
    }
}
