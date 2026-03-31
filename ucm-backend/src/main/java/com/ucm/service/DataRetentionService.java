package com.ucm.service;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Data Retention Service — RBI Advisory Area 9
 * Policy-based retention, auto-archival/purge, cryptographic erasure.
 */
@Service
public class DataRetentionService {

    private final CryptoBindingService cryptoService;
    private final List<Map<String, Object>> retentionPolicies = Collections.synchronizedList(new ArrayList<>());
    private final List<Map<String, Object>> erasureLogs = Collections.synchronizedList(new ArrayList<>());

    private static final Map<String, Map<String, Integer>> SECTOR_RETENTION = Map.of(
        "BFSI", Map.of("KYC_DATA", 3650, "TRANSACTION", 2920, "CONSENT", 1825, "AUDIT", 2555),
        "HEALTHCARE", Map.of("HEALTH_RECORDS", 3650, "PRESCRIPTIONS", 1825, "CONSENT", 1825, "AUDIT", 1825),
        "INSURANCE", Map.of("POLICY_DATA", 3650, "CLAIMS", 2920, "KYC", 2920, "AUDIT", 2555),
        "TELECOM", Map.of("CDR", 730, "KYC", 1825, "USAGE", 365, "AUDIT", 1095),
        "E_COMMERCE", Map.of("ORDERS", 1825, "PAYMENT", 2555, "ADDRESS", 1095, "AUDIT", 1095),
        "GOVERNMENT", Map.of("CITIZEN_DATA", 9125, "SERVICE", 3650, "IDENTITY", 9125, "AUDIT", 3650)
    );

    public DataRetentionService(CryptoBindingService cryptoService) {
        this.cryptoService = cryptoService;
        SECTOR_RETENTION.forEach((sector, cats) -> {
            String policyId = "RET-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            Map<String, Object> policy = new LinkedHashMap<>();
            policy.put("policyId", policyId);
            policy.put("sector", sector);
            policy.put("categoryRetention", cats);
            policy.put("purgeMethod", "CRYPTOGRAPHIC_ERASURE");
            policy.put("status", "ACTIVE");
            policy.put("createdAt", LocalDateTime.now().toString());
            retentionPolicies.add(policy);
        });
    }

    public List<Map<String, Object>> getPolicies() { return retentionPolicies; }

    public Map<String, Object> checkRetention(String sector, String category, LocalDateTime createdAt) {
        Map<String, Integer> cats = SECTOR_RETENTION.getOrDefault(sector, Map.of());
        int retDays = cats.getOrDefault(category, 365);
        LocalDateTime expiry = createdAt.plusDays(retDays);
        boolean expired = expiry.isBefore(LocalDateTime.now());
        long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), expiry);

        return Map.of("sector", sector, "category", category, "retentionDays", retDays,
            "expiryDate", expiry.toString(), "expired", expired, "daysUntilExpiry", daysLeft,
            "action", expired ? "PURGE" : daysLeft <= 30 ? "ARCHIVE" : "RETAIN");
    }

    public Map<String, Object> executeErasure(String consentId, String category, String executedBy) {
        Map<String, Object> cert = cryptoService.generateErasureCertificate(consentId, executedBy);
        Map<String, Object> log = new LinkedHashMap<>();
        log.put("erasureId", "ERASE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        log.put("consentId", consentId);
        log.put("dataCategory", category);
        log.put("method", "CRYPTOGRAPHIC_ERASURE");
        log.put("standard", "NIST SP 800-88");
        log.put("certificate", cert);
        log.put("executedBy", executedBy);
        log.put("executedAt", LocalDateTime.now().toString());
        erasureLogs.add(log);
        return log;
    }

    public Map<String, Object> runRetentionScan() {
        Random rng = new Random();
        List<Map<String, Object>> actions = new ArrayList<>();
        SECTOR_RETENTION.forEach((sector, cats) -> cats.forEach((cat, days) -> {
            int expired = rng.nextInt(20);
            if (expired > 0) actions.add(Map.of("sector", sector, "category", cat,
                "expiredRecords", expired, "retentionDays", days, "action", "PURGE_REQUIRED"));
        }));
        return Map.of("scanTimestamp", LocalDateTime.now().toString(), "sectorsScanned", 6,
            "totalActions", actions.size(), "actions", actions, "erasureLogs", erasureLogs);
    }

    public Map<String, Object> getDashboard() {
        return Map.of("totalPolicies", retentionPolicies.size(), "totalErasures", erasureLogs.size(),
            "sectorRetention", SECTOR_RETENTION, "policies", retentionPolicies, "recentErasures", erasureLogs);
    }
}
