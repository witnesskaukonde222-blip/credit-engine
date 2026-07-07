package com.creditengine.api;

import com.creditengine.decision.DecisionResult;
import com.creditengine.decision.HybridDecisionService;
import com.creditengine.domain.DecisionOutcome;
import com.creditengine.domain.LoanApplication;
import com.creditengine.domain.LoanStatus;
import com.creditengine.domain.Money;
import com.creditengine.repository.LoanEntity;
import com.creditengine.repository.LoanRepository;
import com.creditengine.service.AuditService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {

    private static final Logger log = LoggerFactory.getLogger(ApplicationController.class);
    private static final double DEFAULT_INTEREST_RATE = 0.085;

    private final HybridDecisionService decisionService;
    private final LoanRepository loanRepository;
    private final AuditService auditService;

    public ApplicationController(HybridDecisionService decisionService,
                                  LoanRepository loanRepository,
                                  AuditService auditService) {
        this.decisionService = decisionService;
        this.loanRepository = loanRepository;
        this.auditService = auditService;
    }

    @PostMapping
    public ResponseEntity<?> apply(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId,
            @Valid @RequestBody ApplicationRequest request) {

        try {
            UUID applicationId = UUID.randomUUID();

            LoanApplication application = new LoanApplication(
                    applicationId, tenantId, request.customerId(),
                    Money.of(BigDecimal.valueOf(request.amount()), request.currency()),
                    request.termDays(),
                    "VERIFIED", false, false, false,
                    400, Instant.now()
            );

            DecisionResult result = decisionService.decide(application);

            UUID loanId = null;
            if (result.outcome() == DecisionOutcome.APPROVE) {
                LoanEntity loan = new LoanEntity();
                loan.setTenantId(tenantId);
                loan.setCustomerId(request.customerId());
                loan.setPrincipal(BigDecimal.valueOf(request.amount()));
                loan.setInterestRate(BigDecimal.valueOf(DEFAULT_INTEREST_RATE));
                loan.setTermDays(request.termDays());
                loan.setCurrency(request.currency());
                loan.setStatus(LoanStatus.APPROVED.name());
                loan.setDisbursementRail(request.disbursementRail() != null ? request.disbursementRail() : "WALLET");
                loan.setDueAt(Instant.now().plus(request.termDays(), ChronoUnit.DAYS));
                LoanEntity saved = loanRepository.save(loan);
                loanId = saved.getId();

                auditService.record(tenantId, "SYSTEM", "Loan", loanId,
                        "CREATED", "score=" + result.score());
            }

            auditService.record(tenantId, "SYSTEM", "Decision", applicationId,
                    "DECISION_ISSUED", result.outcome().name() + " score=" + result.score());

            return ResponseEntity.status(HttpStatus.CREATED).body(new ApplicationResponse(
                    result.applicationId(),
                    loanId,
                    result.outcome(),
                    result.score(),
                    result.probabilityOfDefault(),
                    result.modelVersion(),
                    result.reasonCodes(),
                    result.decisionTimeMillis()
            ));

        } catch (Exception e) {
            log.error("Application processing failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getClass().getSimpleName(), "message", e.getMessage()));
        }
    }
}
