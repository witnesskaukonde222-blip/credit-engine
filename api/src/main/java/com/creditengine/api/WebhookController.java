package com.creditengine.api;

import com.creditengine.repository.TransactionEntity;
import com.creditengine.repository.TransactionRepository;
import com.creditengine.service.AuditService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Inbound webhooks from EcoCash, OneMoney, Telecash, InnBucks.
 * Each POST is idempotent: duplicate externalId for the same wallet
 * is silently accepted (returns 200) rather than error.
 * In production, add HMAC-SHA256 signature validation per partner secret.
 */
@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

    private final TransactionRepository transactionRepository;
    private final AuditService auditService;

    public WebhookController(TransactionRepository transactionRepository, AuditService auditService) {
        this.transactionRepository = transactionRepository;
        this.auditService = auditService;
    }

    public record TransactionWebhookRequest(
            @NotBlank String externalId,
            @NotNull UUID walletId,
            @NotBlank String direction,
            @NotNull BigDecimal amount,
            @NotBlank String currency,
            @NotNull Instant postedAt,
            String category,
            String counterpartyName
    ) {}

    @PostMapping("/transactions")
    public ResponseEntity<Void> ingestTransaction(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId,
            @Valid @RequestBody TransactionWebhookRequest request) {

        boolean exists = transactionRepository
                .findByWalletIdOrderByPostedAtDesc(request.walletId())
                .stream()
                .anyMatch(t -> t.getExternalId().equals(request.externalId()));

        if (exists) return ResponseEntity.ok().build();

        TransactionEntity tx = new TransactionEntity();
        tx.setTenantId(tenantId);
        tx.setWalletId(request.walletId());
        tx.setExternalId(request.externalId());
        tx.setPostedAt(request.postedAt());
        tx.setDirection(request.direction());
        tx.setAmount(request.amount());
        tx.setCurrency(request.currency());
        tx.setCategory(request.category() != null ? request.category() : "OTHER");
        tx.setCounterpartyName(request.counterpartyName());

        TransactionEntity saved = transactionRepository.save(tx);
        auditService.record(tenantId, "WEBHOOK", "Transaction",
                saved.getId(), "INGESTED", request.externalId());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    public record KycWebhookRequest(
            @NotNull UUID customerId,
            @NotBlank String status,
            String provider
    ) {}

    @PostMapping("/kyc-updated")
    public ResponseEntity<Void> kycUpdated(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId,
            @RequestBody KycWebhookRequest request) {
        auditService.record(tenantId, "KYC_PROVIDER", "Customer",
                request.customerId(), "KYC_CALLBACK", request.status());
        return ResponseEntity.ok().build();
    }
}
