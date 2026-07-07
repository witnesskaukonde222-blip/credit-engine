package com.creditengine.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AuditEventRepository extends JpaRepository<AuditEventEntity, Long> {
    List<AuditEventEntity> findByTenantIdOrderByIdDesc(UUID tenantId,
        org.springframework.data.domain.Pageable pageable);
    AuditEventEntity findTopByOrderByIdDesc();
}
