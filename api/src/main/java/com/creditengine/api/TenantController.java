package com.creditengine.api;

import com.creditengine.repository.TenantEntity;
import com.creditengine.repository.TenantRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/tenants")
public class TenantController {

    private final TenantRepository tenantRepository;

    public TenantController(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    public record CreateTenantRequest(
            @NotBlank String name,
            @NotBlank String institutionType,
            String rbzLicenseNumber,
            @NotNull BigDecimal interestRateCap,
            @NotNull BigDecimal maxLoanUsd
    ) {}

    @PostMapping
    public ResponseEntity<TenantEntity> create(@Valid @RequestBody CreateTenantRequest request) {
        TenantEntity tenant = new TenantEntity();
        tenant.setName(request.name());
        tenant.setInstitutionType(request.institutionType());
        tenant.setRbzLicenseNumber(request.rbzLicenseNumber());
        tenant.setInterestRateCap(request.interestRateCap());
        tenant.setMaxLoanUsd(request.maxLoanUsd());
        tenant.setStatus("ONBOARDING");
        return ResponseEntity.status(HttpStatus.CREATED).body(tenantRepository.save(tenant));
    }

    @GetMapping
    public List<TenantEntity> list() {
        return tenantRepository.findAll();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<TenantEntity> activate(@PathVariable UUID id) {
        return tenantRepository.findById(id).map(t -> {
            t.setStatus("Active");
            return ResponseEntity.ok(tenantRepository.save(t));
        }).orElse(ResponseEntity.notFound().build());
    }
}
