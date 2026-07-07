package com.creditengine.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class LoanApplication {

    private final UUID id;
    private final UUID tenantId;
    private final UUID customerId;
    private final Money requestedAmount;
    private final int termDays;
    private final String kycStatus;
    private final boolean fraudFlag;
    private final boolean rbzBlacklisted;
    private final boolean hasActiveDefault;
    private final long earliestWalletAgeDays;
    private final Instant submittedAt;

    private LoanStatus decision = LoanStatus.PENDING;
    private final List<String> reasons = new ArrayList<>();

    public LoanApplication(UUID id, UUID tenantId, UUID customerId, Money requestedAmount,
                            int termDays, String kycStatus, boolean fraudFlag,
                            boolean rbzBlacklisted, boolean hasActiveDefault,
                            long earliestWalletAgeDays, Instant submittedAt) {
        this.id = id;
        this.tenantId = tenantId;
        this.customerId = customerId;
        this.requestedAmount = requestedAmount;
        this.termDays = termDays;
        this.kycStatus = kycStatus;
        this.fraudFlag = fraudFlag;
        this.rbzBlacklisted = rbzBlacklisted;
        this.hasActiveDefault = hasActiveDefault;
        this.earliestWalletAgeDays = earliestWalletAgeDays;
        this.submittedAt = submittedAt;
    }

    public void addReason(String code) {
        reasons.add(code);
    }

    public void setDecision(LoanStatus decision) {
        this.decision = decision;
    }

    public boolean isHardDeclined() {
        return decision == LoanStatus.DECLINED;
    }

    public UUID id() { return id; }
    public UUID tenantId() { return tenantId; }
    public UUID customerId() { return customerId; }
    public Money requestedAmount() { return requestedAmount; }
    public int termDays() { return termDays; }
    public String kycStatus() { return kycStatus; }
    public boolean fraudFlag() { return fraudFlag; }
    public boolean rbzBlacklisted() { return rbzBlacklisted; }
    public boolean hasActiveDefault() { return hasActiveDefault; }
    public long earliestWalletAgeDays() { return earliestWalletAgeDays; }
    public Instant submittedAt() { return submittedAt; }
    public LoanStatus decision() { return decision; }
    public List<String> reasons() { return List.copyOf(reasons); }
}
