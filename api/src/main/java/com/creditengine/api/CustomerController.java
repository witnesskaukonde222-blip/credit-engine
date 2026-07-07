package com.creditengine.api;

import com.creditengine.repository.CustomerEntity;
import com.creditengine.repository.CustomerRepository;
import com.creditengine.service.AuditService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final AuditService auditService;

    public CustomerController(CustomerRepository customerRepository, AuditService auditService) {
        this.customerRepository = customerRepository;
        this.auditService = auditService;
    }

    public record CreateCustomerRequest(
            @NotBlank String nationalIdHash,
            @NotNull LocalDate dateOfBirth,
            String gender,
            String region
    ) {}

    @PostMapping
    public ResponseEntity<CustomerEntity> create(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId,
            @RequestBody CreateCustomerRequest request) {

        CustomerEntity customer = new CustomerEntity();
        customer.setTenantId(tenantId);
        customer.setNationalIdHash(request.nationalIdHash());
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setGender(request.gender());
        customer.setRegion(request.region());
        customer.setKycStatus("PENDING");

        CustomerEntity saved = customerRepository.save(customer);
        auditService.record(tenantId, "SYSTEM", "Customer", saved.getId(), "CREATED", saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public List<CustomerEntity> list(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId) {
        return customerRepository.findByTenantId(tenantId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerEntity> get(@PathVariable UUID id) {
        return customerRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/kyc")
    public ResponseEntity<CustomerEntity> updateKyc(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId,
            @PathVariable UUID id,
            @RequestParam String status) {
        return customerRepository.findById(id).map(c -> {
            c.setKycStatus(status);
            if ("VERIFIED".equals(status)) c.setKycVerifiedAt(java.time.Instant.now());
            CustomerEntity saved = customerRepository.save(c);
            auditService.record(tenantId, "SYSTEM", "Customer", id, "KYC_STATUS_CHANGE", status);
            return ResponseEntity.ok(saved);
        }).orElse(ResponseEntity.notFound().build());
    }
}
