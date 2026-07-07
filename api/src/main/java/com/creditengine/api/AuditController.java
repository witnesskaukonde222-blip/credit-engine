package com.creditengine.api;

import com.creditengine.repository.AuditEventEntity;
import com.creditengine.repository.AuditEventRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/audit")
public class AuditController {

    private final AuditEventRepository auditEventRepository;

    public AuditController(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    @GetMapping
    public List<AuditEventEntity> list(
            @RequestHeader(value = "X-Tenant-Id", defaultValue = "00000000-0000-0000-0000-000000000001") UUID tenantId,
            @RequestParam(defaultValue = "50") int limit) {
        return auditEventRepository.findByTenantIdOrderByIdDesc(tenantId, PageRequest.of(0, limit));
    }
}
