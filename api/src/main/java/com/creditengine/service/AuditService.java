package com.creditengine.service;

import com.creditengine.repository.AuditEventEntity;
import com.creditengine.repository.AuditEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Append-only audit log with SHA-256 hash chain.
 * Each event's hash covers (prevHash + entityId + action + payload),
 * so tampering with any row breaks the chain from that point forward.
 */
@Service
public class AuditService {

    private final AuditEventRepository repo;
    private final ObjectMapper mapper;

    public AuditService(AuditEventRepository repo, ObjectMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(UUID tenantId, String actor, String entityType,
                       UUID entityId, String action, Object payload) {
        String payloadJson;
        try {
            payloadJson = mapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            payloadJson = "{}";
        }

        String prevHash = latestHash();
        String hash = sha256(prevHash + entityId + action + payloadJson);

        repo.save(new AuditEventEntity(tenantId, actor, entityType,
                entityId, action, payloadJson, prevHash, hash));
    }

    private String latestHash() {
        AuditEventEntity latest = repo.findTopByOrderByIdDesc();
        return latest == null ? "0000000000000000000000000000000000000000000000000000000000000000"
                : latest.getHash();
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
