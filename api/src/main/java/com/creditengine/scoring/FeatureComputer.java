package com.creditengine.scoring;

import com.creditengine.domain.FeatureVector;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.UUID;

@Service
public class FeatureComputer {

    private static final UUID DEMO_CUSTOMER =
            UUID.fromString("a1000000-0000-0000-0000-000000000001");

    public FeatureVector compute(UUID customerId) {
        if (DEMO_CUSTOMER.equals(customerId)) {
            return strongProfile();
        }
        Random r = new Random(customerId.getMostSignificantBits());
        return new FeatureVector()
                .set("avg_monthly_inflow_usd",      200 + r.nextDouble() * 600)
                .set("inflow_consistency_cv",         0.1 + r.nextDouble() * 0.5)
                .set("avg_monthly_balance_usd",       80 + r.nextDouble() * 300)
                .set("min_monthly_balance_usd",       20 + r.nextDouble() * 100)
                .set("inflow_tx_count_per_month",     5  + r.nextInt(20))
                .set("outflow_tx_count_per_month",    8  + r.nextInt(25))
                .set("cash_in_out_ratio",             0.8 + r.nextDouble() * 0.6)
                .set("utility_on_time_rate",          0.5 + r.nextDouble() * 0.5)
                .set("utility_paid_rate",             0.6 + r.nextDouble() * 0.4)
                .set("wallet_age_days",               30  + r.nextInt(1000))
                .set("distinct_counterparties_30d",   2   + r.nextInt(15))
                .set("income_source_diversity",       r.nextDouble())
                .set("days_since_last_inflow",        r.nextInt(10))
                .set("recurring_obligations_usd",     r.nextDouble() * 150)
                .set("has_salary_pattern",            r.nextBoolean() ? 1.0 : 0.0)
                .set("savings_growth_rate",          -0.05 + r.nextDouble() * 0.2);
    }

    private FeatureVector strongProfile() {
        return new FeatureVector()
                .set("avg_monthly_inflow_usd",      480.0)
                .set("inflow_consistency_cv",         0.12)
                .set("avg_monthly_balance_usd",      210.0)
                .set("min_monthly_balance_usd",       85.0)
                .set("inflow_tx_count_per_month",     14.0)
                .set("outflow_tx_count_per_month",    11.0)
                .set("cash_in_out_ratio",              1.15)
                .set("utility_on_time_rate",           0.95)
                .set("utility_paid_rate",              0.98)
                .set("wallet_age_days",               840.0)
                .set("distinct_counterparties_30d",    9.0)
                .set("income_source_diversity",        0.78)
                .set("days_since_last_inflow",         2.0)
                .set("recurring_obligations_usd",     48.0)
                .set("has_salary_pattern",             1.0)
                .set("savings_growth_rate",            0.06);
    }
}