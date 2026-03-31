package com.ucm.service;

import com.ucm.model.RiskRegister;
import com.ucm.repository.RiskRegisterRepository;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * GRC Core Engine — Governance, Risk & Compliance
 * Implements enterprise-grade risk register, risk scoring (5x5 matrix),
 * compliance heatmaps, and maturity index calculations.
 * Auto-seeds DPDP-specific risks across all sectors.
 */
@Service
public class GRCService {

    private final RiskRegisterRepository riskRepo;
    private static final DateTimeFormatter DTF = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public GRCService(RiskRegisterRepository riskRepo) {
        this.riskRepo = riskRepo;
    }

    @PostConstruct
    public void seedRisks() {
        if (riskRepo.count() > 0) return;

        Object[][] risks = {
            {"ALL", "CONSENT", "Missing or Invalid Consent", "Data processing without valid consent from Data Principals", "Section 6", 4, 5, "Implement automated consent validation at all data processing entry points. Deploy consent form engine with dark pattern prevention."},
            {"ALL", "NOTICE", "Inadequate Privacy Notice", "Privacy notices not provided in Data Principal's preferred language or missing mandatory elements", "Section 5", 3, 4, "Deploy multilingual notice engine. Include all mandated elements: purpose, categories, rights, grievance mechanism."},
            {"ALL", "BREACH", "Delayed Breach Notification", "Failure to notify DPDP Board and affected principals within mandated timeframe", "Section 8(6)", 3, 5, "Implement real-time breach detection. Automate 72-hour notification workflow to DPDP Board."},
            {"ALL", "CHILD_DATA", "Child Data Non-Compliance", "Processing children's data without verifiable guardian consent or conducting behavioural monitoring", "Section 9", 2, 5, "Deploy age verification gates. Block tracking and targeted advertising for minors."},
            {"ALL", "CROSS_BORDER", "Unauthorized Cross-Border Transfer", "Transferring personal data to non-approved jurisdictions without risk assessment", "Section 16", 3, 5, "Maintain approved jurisdiction registry. Implement automated jurisdiction verification before transfers."},
            {"ALL", "RETENTION", "Data Retention Violation", "Retaining personal data beyond purpose fulfillment or after consent withdrawal", "Section 8(7)", 4, 4, "Implement automated retention schedules. Deploy consent-linked erasure triggers including backups."},
            {"ALL", "RIGHTS", "Rights Request Non-Fulfillment", "Failure to fulfill Data Principal rights requests within SLA", "Section 11", 3, 4, "Build self-service rights portal. Define SLA: acknowledgment in 48h, fulfillment in 30 days."},
            {"ALL", "SECURITY", "Inadequate Security Safeguards", "Insufficient technical and organizational security measures for data protection", "Section 8(4)", 3, 5, "Implement quantum-safe encryption. Deploy zero-trust access controls. Regular VAPT testing."},
            {"ALL", "PROCESSOR", "Uncontrolled Processor Access", "Data processors operating without valid contracts or beyond authorized scope", "Section 8(2)", 3, 4, "Audit all processor relationships. Implement DPDP-compliant contracts with monitoring."},
            {"ALL", "GRIEVANCE", "Grievance Resolution Failure", "No formal grievance mechanism or failure to resolve within SLA", "Section 11(2)", 2, 4, "Implement multi-tier grievance system with AI classification. Track SLA compliance."},
            {"BFSI", "SECTOR_RISK", "KYC Data Over-Collection", "Collecting more financial data than necessary for KYC compliance", "Section 8", 4, 4, "Implement data minimization checks. Collect only mandated KYC fields as per RBI guidelines."},
            {"HEALTHCARE", "SECTOR_RISK", "Health Record Unauthorized Access", "Unauthorized access to electronic health records without consent or legitimate purpose", "Section 8", 3, 5, "Implement RBAC + purpose-based access. Integrate with ABDM consent framework."},
            {"TELECOM", "SECTOR_RISK", "CDR and Location Data Exposure", "Call detail records and location data accessed without specific consent", "Section 8", 3, 5, "Deploy granular consent for CDR and location data. Implement TRAI regulation compliance checks."},
            {"ECOMMERCE", "SECTOR_RISK", "Dark Pattern Consent", "Using deceptive UI patterns to manipulate consent decisions", "Section 6", 4, 4, "Audit all consent interfaces. Remove pre-ticked boxes, confusing language, and manipulative designs."},
            {"GOVERNMENT", "SECTOR_RISK", "Aadhaar Data Misuse", "Aadhaar data used beyond permitted purposes or shared without authorization", "Section 7", 2, 5, "Implement virtual ID for non-essential verification. Aadhaar Act compliance checks."},
        };

        int seq = 1;
        for (Object[] r : risks) {
            RiskRegister risk = new RiskRegister();
            risk.setRiskId("RISK-" + String.format("%04d", seq));
            risk.setSectorCode((String) r[0]);
            risk.setCategory((String) r[1]);
            risk.setTitle((String) r[2]);
            risk.setDescription((String) r[3]);
            risk.setDpdpSection((String) r[4]);
            risk.setLikelihood((Integer) r[5]);
            risk.setImpact((Integer) r[6]);
            risk.setRiskScore(((Integer) r[5]) * ((Integer) r[6]) * 1.0);
            risk.setRiskLevel(calculateRiskLevel((Integer) r[5], (Integer) r[6]));
            risk.setMitigation((String) r[7]);
            risk.setOwner("DPO");
            risk.setStatus("OPEN");
            risk.setRiskSource("DPDP Act 2023 Compliance Assessment");
            risk.setCreatedAt(LocalDateTime.now().format(DTF));
            risk.setUpdatedAt(risk.getCreatedAt());
            riskRepo.save(risk);
            seq++;
        }
    }

    private String calculateRiskLevel(int likelihood, int impact) {
        int score = likelihood * impact;
        if (score >= 20) return "CRITICAL";
        if (score >= 12) return "HIGH";
        if (score >= 6) return "MEDIUM";
        return "LOW";
    }

    // ---- CRUD ----
    public RiskRegister create(RiskRegister risk) {
        risk.setRiskId("RISK-" + UUID.randomUUID().toString().substring(0, 8));
        risk.setRiskScore(risk.getLikelihood() * risk.getImpact() * 1.0);
        risk.setRiskLevel(calculateRiskLevel(risk.getLikelihood(), risk.getImpact()));
        risk.setCreatedAt(LocalDateTime.now().format(DTF));
        risk.setUpdatedAt(risk.getCreatedAt());
        return riskRepo.save(risk);
    }

    public RiskRegister update(String riskId, RiskRegister updates) {
        RiskRegister r = riskRepo.findByRiskId(riskId)
                .orElseThrow(() -> new RuntimeException("Risk not found: " + riskId));
        if (updates.getTitle() != null) r.setTitle(updates.getTitle());
        if (updates.getDescription() != null) r.setDescription(updates.getDescription());
        if (updates.getLikelihood() != null) r.setLikelihood(updates.getLikelihood());
        if (updates.getImpact() != null) r.setImpact(updates.getImpact());
        if (updates.getMitigation() != null) r.setMitigation(updates.getMitigation());
        if (updates.getStatus() != null) r.setStatus(updates.getStatus());
        r.setRiskScore(r.getLikelihood() * r.getImpact() * 1.0);
        r.setRiskLevel(calculateRiskLevel(r.getLikelihood(), r.getImpact()));
        r.setUpdatedAt(LocalDateTime.now().format(DTF));
        return riskRepo.save(r);
    }

    // ---- Queries ----
    public List<RiskRegister> getAll() { return riskRepo.findAll(); }
    public Optional<RiskRegister> getByRiskId(String riskId) { return riskRepo.findByRiskId(riskId); }
    public List<RiskRegister> getBySector(String sectorCode) {
        List<RiskRegister> results = new ArrayList<>();
        results.addAll(riskRepo.findBySectorCode("ALL"));
        results.addAll(riskRepo.findBySectorCode(sectorCode));
        return results;
    }
    public List<RiskRegister> getByLevel(String level) { return riskRepo.findByRiskLevel(level); }

    /** 5x5 Risk Heatmap data */
    public Map<String, Object> getHeatmap(String sectorCode) {
        List<RiskRegister> risks = sectorCode != null ? getBySector(sectorCode) : riskRepo.findAll();
        int[][] matrix = new int[5][5];
        for (RiskRegister r : risks) {
            int l = Math.min(r.getLikelihood(), 5) - 1;
            int i = Math.min(r.getImpact(), 5) - 1;
            matrix[l][i]++;
        }
        Map<String, Object> heatmap = new LinkedHashMap<>();
        heatmap.put("matrix", matrix);
        heatmap.put("totalRisks", risks.size());
        heatmap.put("critical", risks.stream().filter(r -> "CRITICAL".equals(r.getRiskLevel())).count());
        heatmap.put("high", risks.stream().filter(r -> "HIGH".equals(r.getRiskLevel())).count());
        heatmap.put("medium", risks.stream().filter(r -> "MEDIUM".equals(r.getRiskLevel())).count());
        heatmap.put("low", risks.stream().filter(r -> "LOW".equals(r.getRiskLevel())).count());
        return heatmap;
    }

    /** Dashboard stats */
    public Map<String, Object> getStats() {
        List<RiskRegister> all = riskRepo.findAll();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalRisks", all.size());
        stats.put("open", all.stream().filter(r -> "OPEN".equals(r.getStatus())).count());
        stats.put("critical", all.stream().filter(r -> "CRITICAL".equals(r.getRiskLevel())).count());
        stats.put("high", all.stream().filter(r -> "HIGH".equals(r.getRiskLevel())).count());
        stats.put("avgRiskScore", all.stream().mapToDouble(r -> r.getRiskScore() != null ? r.getRiskScore() : 0).average().orElse(0));

        // Sector breakdown
        Map<String, Long> bySector = all.stream()
                .collect(Collectors.groupingBy(RiskRegister::getSectorCode, Collectors.counting()));
        stats.put("bySector", bySector);

        // Category breakdown
        Map<String, Long> byCategory = all.stream()
                .collect(Collectors.groupingBy(RiskRegister::getCategory, Collectors.counting()));
        stats.put("byCategory", byCategory);

        return stats;
    }
}
