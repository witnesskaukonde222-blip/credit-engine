package com.creditengine.api;

import com.creditengine.domain.LoanStatus;
import com.creditengine.repository.LoanEntity;
import com.creditengine.repository.LoanRepository;
import com.creditengine.service.AuditService;
import com.creditengine.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    private final LoanRepository loanRepository;
    private final LoanService loanService;
    private final AuditService auditService;

    public LoanController(LoanRepository loanRepository,
                          LoanService loanService,
                          AuditService auditService) {
        this.loanRepository = loanRepository;
        this.loanService = loanService;
        this.auditService = auditService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanEntity> get(@PathVariable UUID id) {
        return loanRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<LoanEntity> listByTenant(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId) {
        return loanRepository.findByTenantId(tenantId);
    }

    @PostMapping("/{id}/accept-terms")
    public ResponseEntity<LoanEntity> acceptTerms(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(loanService.acceptTerms(id, tenantId));
    }

    @PostMapping("/{id}/repay")
    public ResponseEntity<LoanEntity> repay(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId,
            @PathVariable UUID id) {
        return ResponseEntity.ok(loanService.repay(id, tenantId));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<LoanEntity> cancel(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId,
            @PathVariable UUID id) {
        return loanRepository.findById(id).map(loan -> {
            loan.setStatus(LoanStatus.CANCELLED.name());
            LoanEntity saved = loanRepository.save(loan);
            auditService.record(tenantId, "SYSTEM", "Loan", id, "STATUS_CHANGE", "CANCELLED");
            return ResponseEntity.ok(saved);
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/collections")
    public List<LoanEntity> collectionsQueue(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId) {
        return loanService.collectionsQueue(tenantId);
    }
}
