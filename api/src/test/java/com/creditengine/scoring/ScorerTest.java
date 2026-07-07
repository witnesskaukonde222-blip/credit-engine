package com.creditengine.scoring;

import com.creditengine.domain.FeatureVector;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ScorerTest {

    private final LogisticRegressionScorer scorer = new LogisticRegressionScorer();

    @Test
    void probabilityOfDefault_isInUnitInterval() {
        FeatureVector good = new FeatureVector()
                .set("avg_monthly_inflow_usd", 500)
                .set("inflow_consistency_cv", 0.15)
                .set("avg_monthly_balance_usd", 250)
                .set("min_monthly_balance_usd", 80)
                .set("inflow_tx_count_per_month", 12)
                .set("outflow_tx_count_per_month", 10)
                .set("cash_in_out_ratio", 1.1)
                .set("utility_on_time_rate", 0.95)
                .set("utility_paid_rate", 0.98)
                .set("wallet_age_days", 730)
                .set("distinct_counterparties_30d", 8)
                .set("income_source_diversity", 0.75)
                .set("days_since_last_inflow", 2)
                .set("recurring_obligations_usd", 50)
                .set("has_salary_pattern", 1.0)
                .set("savings_growth_rate", 0.05);

        double pd = scorer.probabilityOfDefault(good);
        assertThat(pd).isBetween(0.0, 1.0);
    }

    @Test
    void goodCustomer_scoresHigherThanRiskyCustomer() {
        FeatureVector good = buildFeatures(0.95, 0.98, 500, 730, 0.15);
        FeatureVector risky = buildFeatures(0.20, 0.30, 80, 25, 0.90);

        int goodScore = scorer.toScore(scorer.probabilityOfDefault(good));
        int riskyScore = scorer.toScore(scorer.probabilityOfDefault(risky));

        assertThat(goodScore).isGreaterThan(riskyScore);
    }

    @Test
    void toScore_mapsFullRangeTo0to1000() {
        assertThat(scorer.toScore(0.0)).isEqualTo(1000);
        assertThat(scorer.toScore(1.0)).isEqualTo(0);
        assertThat(scorer.toScore(0.5)).isBetween(400, 600);
    }

    private FeatureVector buildFeatures(double utilityOnTime, double utilityPaid,
                                         double avgInflow, double walletAge, double cv) {
        return new FeatureVector()
                .set("avg_monthly_inflow_usd", avgInflow)
                .set("inflow_consistency_cv", cv)
                .set("avg_monthly_balance_usd", avgInflow * 0.4)
                .set("min_monthly_balance_usd", avgInflow * 0.1)
                .set("inflow_tx_count_per_month", 8)
                .set("outflow_tx_count_per_month", 10)
                .set("cash_in_out_ratio", 1.0)
                .set("utility_on_time_rate", utilityOnTime)
                .set("utility_paid_rate", utilityPaid)
                .set("wallet_age_days", walletAge)
                .set("distinct_counterparties_30d", 5)
                .set("income_source_diversity", 0.5)
                .set("days_since_last_inflow", 3)
                .set("recurring_obligations_usd", 40)
                .set("has_salary_pattern", 0.0)
                .set("savings_growth_rate", 0.02);
    }
}
