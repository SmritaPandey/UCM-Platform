package com.ucm.service;

import com.ucm.model.ConsentRecord;
import com.ucm.model.enums.CaptureMode;
import com.ucm.model.enums.ConsentStatus;
import com.ucm.repository.ConsentRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ConsentService {

    private final ConsentRecordRepository consentRepo;
    private final AuditService auditService;

    public ConsentService(ConsentRecordRepository consentRepo, AuditService auditService) {
        this.consentRepo = consentRepo;
        this.auditService = auditService;
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    @Transactional
    public ConsentRecord createConsent(ConsentRecord record) {
        record.setConsentId(UUID.randomUUID().toString());
        record.setStatus(ConsentStatus.DRAFT);
        record.setVersion(1);
        record.setCreatedAt(now());
        record.setUpdatedAt(now());
        ConsentRecord saved = consentRepo.save(record);

        auditService.log("CONSENT", saved.getConsentId(), "CREATED",
                "SYSTEM", null, "Consent record created");
        return saved;
    }

    @Transactional
    public ConsentRecord presentNotice(String consentId) {
        return transitionStatus(consentId, ConsentStatus.NOTICE_PRESENTED);
    }

    @Transactional
    public ConsentRecord grantConsent(String consentId) {
        ConsentRecord record = transitionStatus(consentId, ConsentStatus.EXPLICIT_GRANTED);
        record.setGrantedAt(now());
        return consentRepo.save(record);
    }

    @Transactional
    public ConsentRecord partialGrant(String consentId) {
        ConsentRecord record = transitionStatus(consentId, ConsentStatus.PARTIAL_GRANTED);
        record.setGrantedAt(now());
        return consentRepo.save(record);
    }

    @Transactional
    public ConsentRecord denyConsent(String consentId) {
        return transitionStatus(consentId, ConsentStatus.DENIED);
    }

    @Transactional
    public ConsentRecord revokeConsent(String consentId) {
        ConsentRecord record = transitionStatus(consentId, ConsentStatus.REVOKED);
        record.setRevokedAt(now());
        return consentRepo.save(record);
    }

    @Transactional
    public ConsentRecord markVoiceCaptured(String consentId) {
        ConsentRecord record = transitionStatus(consentId, ConsentStatus.VOICE_CAPTURED);
        record.setCaptureMode(CaptureMode.VOICE);
        return consentRepo.save(record);
    }

    @Transactional
    public ConsentRecord dispute(String consentId) {
        return transitionStatus(consentId, ConsentStatus.DISPUTED);
    }

    @Transactional
    public ConsentRecord requestReconsent(String consentId) {
        return transitionStatus(consentId, ConsentStatus.RE_CONSENT_REQUIRED);
    }

    private ConsentRecord transitionStatus(String consentId, ConsentStatus targetStatus) {
        ConsentRecord record = consentRepo.findByConsentId(consentId)
                .orElseThrow(() -> new IllegalArgumentException("Consent not found: " + consentId));

        ConsentStatus currentStatus = record.getStatus();
        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw new IllegalStateException(
                    "Invalid transition from " + currentStatus + " to " + targetStatus);
        }

        record.setStatus(targetStatus);
        record.setUpdatedAt(now());
        ConsentRecord saved = consentRepo.save(record);

        auditService.log("CONSENT", consentId, "STATUS_CHANGE",
                "SYSTEM", null,
                "Transitioned from " + currentStatus + " to " + targetStatus);

        return saved;
    }

    public Optional<ConsentRecord> getByConsentId(String consentId) {
        return consentRepo.findByConsentId(consentId);
    }

    public List<ConsentRecord> getAllConsents() {
        return consentRepo.findAll();
    }

    public List<ConsentRecord> getByPrincipal(Long principalId) {
        return consentRepo.findByPrincipalId(principalId);
    }

    public List<ConsentRecord> getBySector(Long sectorId) {
        return consentRepo.findBySectorId(sectorId);
    }

    @Transactional
    public ConsentRecord updateConsent(String consentId, ConsentRecord updates) {
        ConsentRecord record = consentRepo.findByConsentId(consentId)
                .orElseThrow(() -> new IllegalArgumentException("Consent not found: " + consentId));

        if (updates.getConsentText() != null) record.setConsentText(updates.getConsentText());
        if (updates.getLanguage() != null) record.setLanguage(updates.getLanguage());
        if (updates.getDataCategories() != null) record.setDataCategories(updates.getDataCategories());
        if (updates.getChannel() != null) record.setChannel(updates.getChannel());
        if (updates.getExpiresAt() != null) record.setExpiresAt(updates.getExpiresAt());
        record.setVersion(record.getVersion() + 1);
        record.setUpdatedAt(now());

        ConsentRecord saved = consentRepo.save(record);
        auditService.log("CONSENT", consentId, "UPDATED", "SYSTEM", null,
                "Consent record updated to version " + saved.getVersion());
        return saved;
    }

    @Transactional
    public void deleteConsent(String consentId) {
        ConsentRecord record = consentRepo.findByConsentId(consentId)
                .orElseThrow(() -> new IllegalArgumentException("Consent not found: " + consentId));
        consentRepo.delete(record);
        auditService.log("CONSENT", consentId, "DELETED", "SYSTEM", null,
                "Consent record deleted");
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", consentRepo.count());
        stats.put("byStatus", consentRepo.countGroupByStatus());
        stats.put("bySector", consentRepo.countGroupBySector());
        return stats;
    }
}

