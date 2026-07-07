package com.creditengine.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface LoanRepository extends JpaRepository<LoanEntity, UUID> {
    List<LoanEntity> findByCustomerId(UUID customerId);
    List<LoanEntity> findByTenantId(UUID tenantId);
    List<LoanEntity> findByTenantIdAndStatusIn(UUID tenantId, List<String> statuses);
    long countByTenantIdAndStatus(UUID tenantId, String status);
}
