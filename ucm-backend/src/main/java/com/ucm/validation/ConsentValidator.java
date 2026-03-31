package com.ucm.validation;

import com.ucm.model.ConsentRecord;
import com.ucm.model.DataUsageLog;
import com.ucm.model.ValidationAlert;
import com.ucm.model.enums.ConsentStatus;
import com.ucm.repository.ConsentRecordRepository;
import com.ucm.repository.DataUsageLogRepository;
import com.ucm.repository.ValidationAlertRepository;
import com.ucm.sync.EventBus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * Consent Validator — Phase 4
 * Real-time validation: DATA_USAGE vs CONSENT
 * Classifications: VALID, MISUSE, OVERUSE, UNAUTHORIZED
 */
@Service
public class ConsentValidator {

    private static final Logger log = LoggerFactory.getLogger(ConsentValidator.class);

    private final ConsentRecordRepository consentRepo;
    private final DataUsageLogRepository usageRepo;
    private final ValidationAlertRepository alertRepo;
    private final EventBus eventBus;

    public ConsentValidator(ConsentRecordRepository consentRepo,
                           DataUsageLogRepository usageRepo,
                           ValidationAlertRepository alertRepo,
                           EventBus eventBus) {
        this.consentRepo = consentRepo;
        this.usageRepo = usageRepo;
        this.alertRepo = alertRepo;
        this.eventBus = eventBus;
    }

    /**
     * Validate a single data usage log against its consent
     */
    public Map<String, Object> validateUsage(String usageLogId) {
        Map<String, Object> result = new HashMap<>();

        Optional<DataUsageLog> usageOpt = usageRepo.findAll().stream()
            .filter(u -> usageLogId.equals(u.getLogId()))
            .findFirst();

        if (usageOpt.isEmpty()) {
            result.put("status", "NOT_FOUND");
            result.put("message", "Usage log not found: " + usageLogId);
            return result;
        }

        DataUsageLog usage = usageOpt.get();
        String classification = classifyUsage(usage);

        result.put("usageLogId", usageLogId);
        result.put("consentId", usage.getConsentId());
        result.put("classification", classification);
        result.put("dataCategory", usage.getDataCategory());
        result.put("purposeCode", usage.getPurposeCode());

        if (!"VALID".equals(classification)) {
            ValidationAlert alert = createAlert(usage, classification);
            result.put("alertId", alert.getAlertId());
            result.put("severity", alert.getSeverity());
        }

        return result;
    }

    /**
     * Scan all current usage logs and validate
     */
    public Map<String, Object> scanAll() {
        List<DataUsageLog> allLogs = usageRepo.findAll();
        int valid = 0, misuse = 0, overuse = 0, unauthorized = 0;
        List<Map<String, Object>> violations = new ArrayList<>();

        for (DataUsageLog usage : allLogs) {
            String classification = classifyUsage(usage);
            switch (classification) {
                case "VALID": valid++; break;
                case "MISUSE": misuse++; break;
                case "OVERUSE": overuse++; break;
                case "UNAUTHORIZED": unauthorized++; break;
            }
            if (!"VALID".equals(classification)) {
                ValidationAlert alert = createAlert(usage, classification);
                violations.add(Map.of(
                    "logId", usage.getLogId(),
                    "consentId", usage.getConsentId() != null ? usage.getConsentId() : "NONE",
                    "classification", classification,
                    "alertId", alert.getAlertId()
                ));
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalScanned", allLogs.size());
        result.put("valid", valid);
        result.put("misuse", misuse);
        result.put("overuse", overuse);
        result.put("unauthorized", unauthorized);
        result.put("violations", violations);
        result.put("scannedAt", Instant.now().toString());
        return result;
    }

    /**
     * Get open alerts
     */
    public List<ValidationAlert> getOpenAlerts() {
        return alertRepo.findByStatus("OPEN");
    }

    public List<ValidationAlert> getAllAlerts() {
        return alertRepo.findAll();
    }

    public Map<String, Object> getDashboard() {
        List<ValidationAlert> all = alertRepo.findAll();
        long open = all.stream().filter(a -> "OPEN".equals(a.getStatus())).count();
        long critical = all.stream().filter(a -> "CRITICAL".equals(a.getSeverity())).count();
        Map<String, Long> byClassification = new HashMap<>();
        for (ValidationAlert a : all) {
            byClassification.merge(a.getClassification(), 1L, Long::sum);
        }
        return Map.of(
            "totalAlerts", all.size(),
            "openAlerts", open,
            "criticalAlerts", critical,
            "byClassification", byClassification,
            "alerts", all
        );
    }

    public ValidationAlert resolveAlert(String alertId, String resolvedBy) {
        Optional<ValidationAlert> opt = alertRepo.findByAlertId(alertId);
        if (opt.isEmpty()) return null;
        ValidationAlert alert = opt.get();
        alert.setStatus("RESOLVED");
        alert.setResolvedAt(Instant.now().toString());
        alert.setResolvedBy(resolvedBy);
        return alertRepo.save(alert);
    }

    // --- Private helpers ---

    private String classifyUsage(DataUsageLog usage) {
        // If already classified, return existing
        if (usage.getClassification() != null && !"VALID".equals(usage.getClassification())) {
            return usage.getClassification();
        }

        // No consent linked → UNAUTHORIZED
        if (usage.getConsentId() == null || usage.getConsentId().isEmpty()) {
            return "UNAUTHORIZED";
        }

        // Find matching consent
        Optional<ConsentRecord> consentOpt = consentRepo.findByConsentId(usage.getConsentId());
        if (consentOpt.isEmpty()) {
            return "UNAUTHORIZED";
        }

        ConsentRecord consent = consentOpt.get();

        // Consent not granted → MISUSE
        if (consent.getStatus() != ConsentStatus.EXPLICIT_GRANTED &&
            consent.getStatus() != ConsentStatus.PARTIAL_GRANTED) {
            return "MISUSE";
        }

        // Consent expired → OVERUSE
        if (consent.getExpiresAt() != null && !consent.getExpiresAt().isEmpty()) {
            if (Instant.now().toString().compareTo(consent.getExpiresAt()) > 0) {
                return "OVERUSE";
            }
        }

        // Check data category against consented categories
        if (consent.getDataCategories() != null && usage.getDataCategory() != null) {
            if (!consent.getDataCategories().contains(usage.getDataCategory())) {
                return "OVERUSE";
            }
        }

        return "VALID";
    }

    private ValidationAlert createAlert(DataUsageLog usage, String classification) {
        ValidationAlert alert = new ValidationAlert();
        alert.setAlertId("VALERT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        alert.setConsentId(usage.getConsentId());
        alert.setUsageLogId(usage.getLogId());
        alert.setClassification(classification);
        alert.setDataCategory(usage.getDataCategory());
        alert.setPurposeUsed(usage.getPurposeCode());

        // Set severity based on classification
        switch (classification) {
            case "UNAUTHORIZED": alert.setSeverity("CRITICAL"); break;
            case "MISUSE": alert.setSeverity("HIGH"); break;
            case "OVERUSE": alert.setSeverity("MEDIUM"); break;
            default: alert.setSeverity("LOW");
        }

        alert.setDescription(String.format("Data usage '%s' for purpose '%s' classified as %s",
            usage.getActionType(), usage.getPurposeCode(), classification));
        alert.setCreatedAt(Instant.now().toString());

        ValidationAlert saved = alertRepo.save(alert);

        // Publish event
        eventBus.publish(EventBus.VALIDATION_ALERT, Map.of(
            "alertId", saved.getAlertId(),
            "classification", classification,
            "severity", alert.getSeverity()
        ));

        return saved;
    }
}
