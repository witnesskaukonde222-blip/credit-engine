package com.creditengine.rules;

import com.creditengine.domain.LoanApplication;
import org.springframework.stereotype.Component;

public final class HardRules {

    private HardRules() {
    }

    @Component
    public static class KycVerified implements HardRule {
        public String code() { return "KYC_NOT_VERIFIED"; }
        public int salience() { return 100; }
        public boolean passes(LoanApplication app) {
            return "VERIFIED".equals(app.kycStatus());
        }
    }

    @Component
    public static class NoFraudFlag implements HardRule {
        public String code() { return "FRAUD_FLAG_ACTIVE"; }
        public int salience() { return 100; }
        public boolean passes(LoanApplication app) {
            return !app.fraudFlag();
        }
    }

    @Component
    public static class MinimumAccountAge implements HardRule {
        public String code() { return "ACCOUNT_TOO_NEW"; }
        public int salience() { return 90; }
        public boolean passes(LoanApplication app) {
            return app.earliestWalletAgeDays() >= 30;
        }
    }

    @Component
    public static class NotRbzBlacklisted implements HardRule {
        public String code() { return "RBZ_BLACKLIST"; }
        public int salience() { return 100; }
        public boolean passes(LoanApplication app) {
            return !app.rbzBlacklisted();
        }
    }

    @Component
    public static class NoActiveDefault implements HardRule {
        public String code() { return "EXISTING_DEFAULT"; }
        public int salience() { return 95; }
        public boolean passes(LoanApplication app) {
            return !app.hasActiveDefault();
        }
    }
}
