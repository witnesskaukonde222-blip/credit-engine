package com.creditengine.api;

import com.creditengine.repository.CustomerRepository;
import com.creditengine.repository.LoanRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
public class DashboardController {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;

    public DashboardController(LoanRepository loanRepository,
                                CustomerRepository customerRepository) {
        this.loanRepository = loanRepository;
        this.customerRepository = customerRepository;
    }

    @GetMapping
    public Map<String, Object> stats(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId) {
        long totalLoans = loanRepository.countByTenantIdAndStatus(tenantId, "ACTIVE") +
                          loanRepository.countByTenantIdAndStatus(tenantId, "DISBURSED");
        long repaid = loanRepository.countByTenantIdAndStatus(tenantId, "REPAID");
        long defaulted = loanRepository.countByTenantIdAndStatus(tenantId, "DEFAULTED");
        long customers = customerRepository.findByTenantId(tenantId).size();

        return Map.of(
                "activeLoans", totalLoans,
                "repaidLoans", repaid,
                "defaultedLoans", defaulted,
                "totalCustomers", customers,
                "modelVersion", "v20260601"
        );
    }
}
