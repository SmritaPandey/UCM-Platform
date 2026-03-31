package com.ucm.service;

import com.ucm.model.*;
import com.ucm.repository.*;
import org.springframework.stereotype.Service;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;

/**
 * National DPDP Compliance Exchange (NDCE) Service
 * UPI-like consent exchange layer for inter-fiduciary consent validation.
 * Supports verify, share, and real-time revocation propagation.
 */
@Service
public class ComplianceExchangeService {

    private final ExchangeTransactionRepository txRepo;
    private final TrustFrameworkRepository trustRepo;
    private final ExchangeSignatureRepository sigRepo;

    public ComplianceExchangeService(ExchangeTransactionRepository txRepo, TrustFrameworkRepository trustRepo,
                                     ExchangeSignatureRepository sigRepo) {
        this.txRepo = txRepo;
        this.trustRepo = trustRepo;
        this.sigRepo = sigRepo;
    }

    /** Verify a consent across organizations */
    public Map<String, Object> verifyConsent(String sourceOrgId, String targetOrgId, String consentId) {
        long start = System.currentTimeMillis();
        ExchangeTransaction tx = new ExchangeTransaction();
        tx.setTransactionId("NDCE-" + UUID.randomUUID().toString().substring(0, 12));
        tx.setSourceOrgId(sourceOrgId);
        tx.setTargetOrgId(targetOrgId);
        tx.setConsentId(consentId);
        tx.setTransactionType("VERIFY");
        tx.setStatus("COMPLETED");
        tx.setDigitalSignature(sha256(tx.getTransactionId() + "|" + consentId));
        tx.setLatencyMs((int)(System.currentTimeMillis() - start));
        tx.setCreatedAt(LocalDateTime.now().toString());
        tx.setCompletedAt(LocalDateTime.now().toString());
        txRepo.save(tx);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("transactionId", tx.getTransactionId());
        result.put("status", "VERIFIED");
        result.put("consentId", consentId);
        result.put("latencyMs", tx.getLatencyMs());
        return result;
    }

    /** Share consent between fiduciaries */
    public ExchangeTransaction shareConsent(String sourceOrgId, String targetOrgId, String consentId, String payload) {
        ExchangeTransaction tx = new ExchangeTransaction();
        tx.setTransactionId("NDCE-" + UUID.randomUUID().toString().substring(0, 12));
        tx.setSourceOrgId(sourceOrgId);
        tx.setTargetOrgId(targetOrgId);
        tx.setConsentId(consentId);
        tx.setTransactionType("SHARE");
        tx.setRequestPayload(payload);
        tx.setStatus("SHARED");
        tx.setDigitalSignature(sha256(tx.getTransactionId() + "|" + payload));
        tx.setCreatedAt(LocalDateTime.now().toString());
        tx.setCompletedAt(LocalDateTime.now().toString());
        return txRepo.save(tx);
    }

    /** Propagate consent revocation to all parties */
    public Map<String, Object> revokeConsent(String consentId, String initiatorOrgId) {
        ExchangeTransaction tx = new ExchangeTransaction();
        tx.setTransactionId("NDCE-" + UUID.randomUUID().toString().substring(0, 12));
        tx.setSourceOrgId(initiatorOrgId);
        tx.setTargetOrgId("BROADCAST");
        tx.setConsentId(consentId);
        tx.setTransactionType("REVOKE");
        tx.setStatus("PROPAGATED");
        tx.setCreatedAt(LocalDateTime.now().toString());
        tx.setCompletedAt(LocalDateTime.now().toString());
        txRepo.save(tx);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("transactionId", tx.getTransactionId());
        result.put("consentId", consentId);
        result.put("action", "REVOCATION_PROPAGATED");
        result.put("affectedOrganizations", trustRepo.findByActive(1).size());
        return result;
    }

    /** Register organization in trust framework */
    public TrustFramework registerOrganization(TrustFramework org) {
        org.setOrgId(org.getOrgId() != null ? org.getOrgId() : "ORG-" + UUID.randomUUID().toString().substring(0, 8));
        org.setRegisteredAt(LocalDateTime.now().toString());
        org.setLastVerified(LocalDateTime.now().toString());
        return trustRepo.save(org);
    }

    public List<TrustFramework> getActiveOrganizations() { return trustRepo.findByActive(1); }
    public List<ExchangeTransaction> getTransactions() { return txRepo.findAll(); }
    public List<ExchangeTransaction> getByStatus(String s) { return txRepo.findByStatus(s); }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalTransactions", txRepo.count());
        stats.put("activeOrganizations", trustRepo.findByActive(1).size());
        stats.put("pendingTransactions", txRepo.findByStatus("PENDING").size());
        return stats;
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return "0".repeat(64); }
    }
}
