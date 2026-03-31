package com.ucm.service;

import com.ucm.model.ChildDataProtection;
import com.ucm.model.ObligationTracker;
import com.ucm.model.EvidenceRecord;
import com.ucm.repository.ChildDataProtectionRepository;
import com.ucm.repository.ObligationTrackerRepository;
import com.ucm.repository.EvidenceRecordRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Extended Protection Services:
 * - Child Data Protection (DPDP Section 9)
 * - Fiduciary Obligation Tracking (DPDP Section 8)
 * - Digital Evidence Vault (Legal Admissibility)
 */
@Service
public class ProtectionService {

    private final ChildDataProtectionRepository childRepo;
    private final ObligationTrackerRepository obligationRepo;
    private final EvidenceRecordRepository evidenceRepo;
    private final AuditService auditService;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final int MINOR_AGE = 18; // DPDP Act threshold

    public ProtectionService(ChildDataProtectionRepository childRepo,
                              ObligationTrackerRepository obligationRepo,
                              EvidenceRecordRepository evidenceRepo,
                              AuditService auditService) {
        this.childRepo = childRepo;
        this.obligationRepo = obligationRepo;
        this.evidenceRepo = evidenceRepo;
        this.auditService = auditService;
    }

    // ============== CHILD DATA PROTECTION ==============

    public ChildDataProtection registerChildProtection(ChildDataProtection protection) {
        protection.setProtectionId("CDP-" + UUID.randomUUID().toString().substring(0, 8));
        protection.setCreatedAt(LocalDateTime.now().format(DTF));
        protection.setUpdatedAt(protection.getCreatedAt());

        // Age verification
        if (protection.getDateOfBirth() != null) {
            LocalDate dob = LocalDate.parse(protection.getDateOfBirth());
            int age = Period.between(dob, LocalDate.now()).getYears();
            protection.setIsMinor(age < MINOR_AGE ? 1 : 0);
        }

        // Default restricted categories for minors
        if (protection.getIsMinor() == 1 && protection.getRestrictedCategories() == null) {
            protection.setRestrictedCategories(
                "[\"BEHAVIORAL_TRACKING\",\"TARGETED_ADVERTISING\",\"PROFILING\",\"LOCATION_TRACKING\"]"
            );
        }

        // Enhanced safeguards
        if (protection.getIsMinor() == 1 && protection.getEnhancedSafeguards() == null) {
            protection.setEnhancedSafeguards(
                "{\"guardian_consent_required\":true,\"data_minimization\":\"strict\"," +
                "\"retention_limit\":\"minimum_necessary\",\"no_tracking\":true," +
                "\"no_behavioral_monitoring\":true}"
            );
        }

        ChildDataProtection saved = childRepo.save(protection);
        auditService.log("CHILD_PROTECTION", saved.getProtectionId(), "REGISTERED",
                "SYSTEM", "SYSTEM",
                String.format("{\"isMinor\":%d,\"ageVerified\":%d}",
                        protection.getIsMinor(), protection.getAgeVerified()));
        return saved;
    }

    public boolean isMinor(Long principalId) {
        return childRepo.findByPrincipalId(principalId)
                .map(p -> p.getIsMinor() == 1)
                .orElse(false);
    }

    public boolean hasGuardianConsent(Long principalId) {
        return childRepo.findByPrincipalId(principalId)
                .map(p -> p.getGuardianVerified() == 1 && p.getGuardianConsentId() != null)
                .orElse(false);
    }

    /** Check if processing is allowed for a child */
    public Map<String, Object> validateChildProcessing(Long principalId, String dataCategory) {
        Map<String, Object> result = new LinkedHashMap<>();
        var protection = childRepo.findByPrincipalId(principalId);

        if (protection.isEmpty()) {
            result.put("allowed", true);
            result.put("reason", "Not identified as minor");
            return result;
        }

        var p = protection.get();
        if (p.getIsMinor() != 1) {
            result.put("allowed", true);
            result.put("reason", "Principal is not a minor");
            return result;
        }

        // Check guardian consent
        if (!hasGuardianConsent(principalId)) {
            result.put("allowed", false);
            result.put("reason", "Guardian consent required for minor (DPDP Section 9)");
            result.put("legalBasis", "Section 9(1) — Verifiable guardian consent required");
            return result;
        }

        // Check restricted categories
        String restricted = p.getRestrictedCategories();
        if (restricted != null && restricted.toLowerCase().contains(dataCategory.toLowerCase())) {
            result.put("allowed", false);
            result.put("reason", "Data category restricted for minors: " + dataCategory);
            result.put("legalBasis", "Section 9(2) — Restrictions on processing child data");
            return result;
        }

        result.put("allowed", true);
        result.put("reason", "Guardian consent verified, category not restricted");
        return result;
    }

    // ============== OBLIGATION TRACKING ==============

    public ObligationTracker createTracker(ObligationTracker tracker) {
        tracker.setTrackerId("OBL-" + UUID.randomUUID().toString().substring(0, 8));
        tracker.setCreatedAt(LocalDateTime.now().format(DTF));
        tracker.setUpdatedAt(tracker.getCreatedAt());
        tracker.setLastAssessed(tracker.getCreatedAt());
        return obligationRepo.save(tracker);
    }

    public ObligationTracker assessObligation(String trackerId, int score, String details) {
        ObligationTracker t = obligationRepo.findByTrackerId(trackerId)
                .orElseThrow(() -> new RuntimeException("Obligation tracker not found: " + trackerId));
        t.setComplianceScore(score);
        t.setLastAssessed(LocalDateTime.now().format(DTF));
        t.setUpdatedAt(LocalDateTime.now().format(DTF));
        t.setDetails(details);

        if (score >= 80) t.setStatus("COMPLIANT");
        else if (score >= 50) t.setStatus("AT_RISK");
        else t.setStatus("NON_COMPLIANT");

        if (score < 50) {
            t.setViolationsCount(t.getViolationsCount() + 1);
            auditService.log("OBLIGATION", trackerId, "VIOLATION_DETECTED",
                    "SYSTEM", "SYSTEM",
                    String.format("{\"score\":%d,\"type\":\"%s\"}", score, t.getObligationType()));
        }

        return obligationRepo.save(t);
    }

    public List<ObligationTracker> getByFiduciary(Long fiduciaryId) {
        return obligationRepo.findByFiduciaryId(fiduciaryId);
    }

    public List<ObligationTracker> getNonCompliant() {
        return obligationRepo.findByStatus("NON_COMPLIANT");
    }

    /** Overall compliance score for a fiduciary */
    public Map<String, Object> getFiduciaryComplianceScore(Long fiduciaryId) {
        List<ObligationTracker> obligations = obligationRepo.findByFiduciaryId(fiduciaryId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("fiduciaryId", fiduciaryId);
        result.put("totalObligations", obligations.size());

        if (obligations.isEmpty()) {
            result.put("overallScore", 0);
            return result;
        }

        int totalScore = obligations.stream()
                .filter(o -> o.getComplianceScore() != null)
                .mapToInt(ObligationTracker::getComplianceScore)
                .sum();
        long scored = obligations.stream()
                .filter(o -> o.getComplianceScore() != null)
                .count();

        result.put("overallScore", scored > 0 ? totalScore / scored : 0);
        result.put("compliant", obligations.stream().filter(o -> "COMPLIANT".equals(o.getStatus())).count());
        result.put("atRisk", obligations.stream().filter(o -> "AT_RISK".equals(o.getStatus())).count());
        result.put("nonCompliant", obligations.stream().filter(o -> "NON_COMPLIANT".equals(o.getStatus())).count());
        result.put("totalViolations", obligations.stream().mapToInt(ObligationTracker::getViolationsCount).sum());
        return result;
    }

    // ============== DIGITAL EVIDENCE VAULT ==============

    public EvidenceRecord storeEvidence(EvidenceRecord evidence) {
        evidence.setEvidenceId("EVD-" + UUID.randomUUID().toString().substring(0, 8));
        evidence.setCreatedAt(LocalDateTime.now().format(DTF));
        evidence.setLegalAdmissible(1);

        auditService.log("EVIDENCE", evidence.getEvidenceId(), "STORED",
                "SYSTEM", "SYSTEM",
                String.format("{\"entityType\":\"%s\",\"entityId\":\"%s\",\"type\":\"%s\"}",
                        evidence.getEntityType(), evidence.getEntityId(), evidence.getEvidenceType()));
        return evidenceRepo.save(evidence);
    }

    public List<EvidenceRecord> getEvidenceForEntity(String entityType, String entityId) {
        return evidenceRepo.findByEntityTypeAndEntityId(entityType, entityId);
    }

    public List<EvidenceRecord> getAllAdmissibleEvidence() {
        return evidenceRepo.findByLegalAdmissible(1);
    }
}
