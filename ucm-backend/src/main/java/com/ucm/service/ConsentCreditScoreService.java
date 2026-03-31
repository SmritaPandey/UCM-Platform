package com.ucm.service;

import com.ucm.model.*;
import com.ucm.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Consent Credit Score (CCS) Service
 * Calculates compliance trust score (0–100) for organizations.
 * Weighted parameters: consent coverage, misuse, breach frequency,
 * grievance resolution, vendor risk, data retention compliance.
 */
@Service
public class ConsentCreditScoreService {

    private final ConsentCreditScoreRepository scoreRepo;
    private final CreditScoreHistoryRepository historyRepo;

    // Weighted parameters for score calculation
    private static final double W_COVERAGE   = 0.30;
    private static final double W_MISUSE     = 0.15;
    private static final double W_BREACH     = 0.20;
    private static final double W_GRIEVANCE  = 0.15;
    private static final double W_VENDOR     = 0.10;
    private static final double W_RETENTION  = 0.10;

    public ConsentCreditScoreService(ConsentCreditScoreRepository scoreRepo, CreditScoreHistoryRepository historyRepo) {
        this.scoreRepo = scoreRepo;
        this.historyRepo = historyRepo;
    }

    /** Calculate or recalculate score for a fiduciary */
    public ConsentCreditScore calculateScore(Long fiduciaryId, String orgName, String sectorCode,
                                             double coverage, double misuse, double breachRate,
                                             double grievanceTime, double vendorRisk, double retention) {
        double score = (coverage * W_COVERAGE)
                     + ((100 - misuse) * W_MISUSE)
                     + ((100 - breachRate) * W_BREACH)
                     + ((100 - Math.min(grievanceTime, 100)) * W_GRIEVANCE)
                     + ((100 - vendorRisk) * W_VENDOR)
                     + (retention * W_RETENTION);
        score = Math.max(0, Math.min(100, score));

        String riskLevel = score >= 80 ? "LOW" : score >= 50 ? "MEDIUM" : "HIGH";
        String trustIndex = score >= 90 ? "PLATINUM" : score >= 75 ? "GOLD" : score >= 50 ? "STANDARD" : "AT_RISK";
        String certLevel = score >= 90 ? "DPDP-CERTIFIED-PLATINUM" : score >= 75 ? "DPDP-CERTIFIED-GOLD" : score >= 50 ? "DPDP-CERTIFIED" : "NON-COMPLIANT";

        // Find existing or create new
        List<ConsentCreditScore> existing = scoreRepo.findByFiduciaryId(fiduciaryId);
        ConsentCreditScore ccs = existing.isEmpty() ? new ConsentCreditScore() : existing.get(0);

        ccs.setScoreId(ccs.getScoreId() != null ? ccs.getScoreId() : "CCS-" + UUID.randomUUID().toString().substring(0, 8));
        ccs.setFiduciaryId(fiduciaryId);
        ccs.setOrganizationName(orgName);
        ccs.setSectorCode(sectorCode);
        ccs.setOverallScore(Math.round(score * 100.0) / 100.0);
        ccs.setConsentCoverage(coverage);
        ccs.setMisusePenalty(misuse);
        ccs.setBreachPenalty(breachRate);
        ccs.setGrievanceScore(grievanceTime);
        ccs.setVendorRiskScore(vendorRisk);
        ccs.setRetentionScore(retention);
        ccs.setRiskLevel(riskLevel);
        ccs.setTrustIndex(trustIndex);
        ccs.setCertificateLevel(certLevel);
        ccs.setValidFrom(LocalDateTime.now().toString());
        ccs.setValidUntil(LocalDateTime.now().plusMonths(3).toString());
        ccs.setCalculatedAt(LocalDateTime.now().toString());

        ConsentCreditScore saved = scoreRepo.save(ccs);

        // Record history
        CreditScoreHistory h = new CreditScoreHistory();
        h.setHistoryId("CSH-" + UUID.randomUUID().toString().substring(0, 8));
        h.setScoreId(saved.getScoreId());
        h.setFiduciaryId(fiduciaryId);
        h.setScoreValue(score);
        h.setRiskLevel(riskLevel);
        h.setChangeReason("Score recalculated");
        h.setRecordedAt(LocalDateTime.now().toString());
        historyRepo.save(h);

        return saved;
    }

    public Optional<ConsentCreditScore> getByScoreId(String scoreId) { return scoreRepo.findByScoreId(scoreId); }
    public List<ConsentCreditScore> getByFiduciary(Long id) { return scoreRepo.findByFiduciaryId(id); }
    public List<ConsentCreditScore> getBySector(String s) { return scoreRepo.findBySectorCode(s); }
    public List<ConsentCreditScore> getByRiskLevel(String r) { return scoreRepo.findByRiskLevel(r); }
    public List<ConsentCreditScore> getAll() { return scoreRepo.findAll(); }
    public List<CreditScoreHistory> getHistory(String scoreId) { return historyRepo.findByScoreIdOrderByRecordedAtDesc(scoreId); }

    public Map<String, Object> getStats() {
        List<ConsentCreditScore> all = scoreRepo.findAll();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalScored", all.size());
        stats.put("averageScore", all.stream().mapToDouble(ConsentCreditScore::getOverallScore).average().orElse(0));
        stats.put("lowRisk", all.stream().filter(s -> "LOW".equals(s.getRiskLevel())).count());
        stats.put("mediumRisk", all.stream().filter(s -> "MEDIUM".equals(s.getRiskLevel())).count());
        stats.put("highRisk", all.stream().filter(s -> "HIGH".equals(s.getRiskLevel())).count());
        return stats;
    }
}
