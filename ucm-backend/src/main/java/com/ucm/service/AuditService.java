package com.ucm.service;

import com.ucm.model.AuditLog;
import com.ucm.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class AuditService {

    private final AuditLogRepository auditRepo;

    public AuditService(AuditLogRepository auditRepo) {
        this.auditRepo = auditRepo;
    }

    /**
     * Creates an immutable, hash-chained audit log entry.
     * Each entry's hash depends on the previous entry's hash, creating a tamper-evident chain.
     */
    public AuditLog log(String entityType, String entityId, String action,
                        String actorType, String actorId, String details) {
        AuditLog entry = new AuditLog();
        entry.setEventId(UUID.randomUUID().toString());
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        entry.setAction(action);
        entry.setActorType(actorType);
        entry.setActorId(actorId);
        entry.setDetails(details);
        entry.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // Build chain hash
        String previousHash = auditRepo.findTopByOrderByIdDesc()
                .map(AuditLog::getHash)
                .orElse("GENESIS");
        entry.setPreviousHash(previousHash);

        String payload = entry.getEventId() + "|" + entityType + "|" + entityId + "|"
                + action + "|" + entry.getTimestamp() + "|" + previousHash;
        entry.setHash(sha256(payload));

        return auditRepo.save(entry);
    }

    public List<AuditLog> getByEntity(String entityType, String entityId) {
        return auditRepo.findByEntityTypeAndEntityId(entityType, entityId);
    }

    public List<AuditLog> getAll() {
        return auditRepo.findAll();
    }

    /**
     * Validates the integrity of the entire audit chain.
     * Returns true if no tampering detected.
     */
    public boolean validateChain() {
        List<AuditLog> entries = auditRepo.findAll();
        String expectedPrevious = "GENESIS";

        for (AuditLog entry : entries) {
            if (!expectedPrevious.equals(entry.getPreviousHash())) {
                return false;
            }

            String payload = entry.getEventId() + "|" + entry.getEntityType() + "|"
                    + entry.getEntityId() + "|" + entry.getAction() + "|"
                    + entry.getTimestamp() + "|" + entry.getPreviousHash();
            String computedHash = sha256(payload);

            if (!computedHash.equals(entry.getHash())) {
                return false;
            }

            expectedPrevious = entry.getHash();
        }

        return true;
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
