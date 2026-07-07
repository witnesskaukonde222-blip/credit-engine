package com.creditengine.rules;

import com.creditengine.domain.LoanApplication;
import com.creditengine.domain.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RuleEngineTest {

    private final RuleEngine engine = new RuleEngine(List.of(
            new HardRules.KycVerified(),
            new HardRules.NoFraudFlag(),
            new HardRules.MinimumAccountAge(),
            new HardRules.NotRbzBlacklisted(),
            new HardRules.NoActiveDefault()
    ));

    @Test
    void allRulesPass_returnsNoHardDecline() {
        LoanApplication app = validApplication();
        RuleResult result = engine.evaluate(app);
        assertThat(result.hardDecline()).isFalse();
        assertThat(result.reasons()).isEmpty();
    }

    @Test
    void kycNotVerified_triggersHardDecline() {
        LoanApplication app = new LoanApplication(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                Money.of(100, "USD"), 30,
                "PENDING", false, false, false, 400, Instant.now());

        RuleResult result = engine.evaluate(app);
        assertThat(result.hardDecline()).isTrue();
        assertThat(result.reasons()).contains("KYC_NOT_VERIFIED");
    }

    @Test
    void fraudFlag_triggersHardDecline() {
        LoanApplication app = new LoanApplication(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                Money.of(100, "USD"), 30,
                "VERIFIED", true, false, false, 400, Instant.now());

        RuleResult result = engine.evaluate(app);
        assertThat(result.hardDecline()).isTrue();
        assertThat(result.reasons()).contains("FRAUD_FLAG_ACTIVE");
    }

    @Test
    void accountTooNew_triggersHardDecline() {
        LoanApplication app = new LoanApplication(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                Money.of(100, "USD"), 30,
                "VERIFIED", false, false, false, 10, Instant.now());

        RuleResult result = engine.evaluate(app);
        assertThat(result.hardDecline()).isTrue();
        assertThat(result.reasons()).contains("ACCOUNT_TOO_NEW");
    }

    @Test
    void rbzBlacklisted_triggersHardDecline() {
        LoanApplication app = new LoanApplication(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                Money.of(100, "USD"), 30,
                "VERIFIED", false, true, false, 400, Instant.now());

        RuleResult result = engine.evaluate(app);
        assertThat(result.hardDecline()).isTrue();
        assertThat(result.reasons()).contains("RBZ_BLACKLIST");
    }

    private LoanApplication validApplication() {
        return new LoanApplication(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                Money.of(300, "USD"), 30,
                "VERIFIED", false, false, false, 400, Instant.now());
    }
}
