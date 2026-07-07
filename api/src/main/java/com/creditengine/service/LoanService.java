package com.creditengine.service;

import com.creditengine.domain.LoanStatus;
import com.creditengine.repository.LoanEntity;
import com.creditengine.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final AuditService auditService;

    public LoanService(LoanRepository loanRepository, AuditService auditService) {
        this.loanRepository = loanRepository;
        this.auditService = auditService;
    }

    @Transactional
    public LoanEntity acceptTerms(UUID loanId, UUID tenantId) {
        LoanEntity loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanId));

        if (!loan.getStatus().equals(LoanStatus.APPROVED.name())) {
            throw new IllegalStateException("Loan is not in APPROVED state");
        }

        loan.setStatus(LoanStatus.DISBURSED.name());
        loan.setDisbursedAt(Instant.now());
        loan.setDisbursementRef("DSB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        LoanEntity saved = loanRepository.save(loan);

        auditService.record(tenantId, "SYSTEM", "Loan", loanId,
                "STATUS_CHANGE", "APPROVED -> DISBURSED via " + loan.getDisbursementRail());
        return saved;
    }

    @Transactional
    public LoanEntity repay(UUID loanId, UUID tenantId) {
        LoanEntity loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanId));

        if (!loan.getStatus().equals(LoanStatus.DISBURSED.name()) &&
            !loan.getStatus().equals(LoanStatus.ACTIVE.name())) {
            throw new IllegalStateException("Loan cannot be repaid in current state");
        }

        loan.setStatus(LoanStatus.REPAID.name());
        LoanEntity saved = loanRepository.save(loan);

        auditService.record(tenantId, "SYSTEM", "Loan", loanId,
                "STATUS_CHANGE", "REPAID");
        return saved;
    }

    public List<LoanEntity> collectionsQueue(UUID tenantId) {
        return loanRepository.findByTenantIdAndStatusIn(tenantId,
                List.of(LoanStatus.ACTIVE.name(), LoanStatus.DISBURSED.name(),
                        LoanStatus.DEFAULTED.name()));
    }
}
