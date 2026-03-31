package com.ucm.service;

import com.ucm.model.RBIDomain;
import com.ucm.repository.RBIDomainRepository;
import com.ucm.sync.EventBus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * RBI Compliance Service — Phase 5
 * 12 RBI Advisory 3/2026 compliance domains with scoring and RACI
 */
@Service
public class RBIComplianceService {

    private final RBIDomainRepository repo;
    private final EventBus eventBus;

    // 12 RBI domains definition
    private static final String[][] DOMAIN_DEFS = {
        {"GOV", "IT Governance", "Board-level IT governance, strategy, and oversight"},
        {"DCLS", "Data Classification", "Data classification, labeling, and handling procedures"},
        {"ACTL", "Access Control", "Identity management, access control, and privilege management"},
        {"DLP", "Data Loss Prevention", "DLP controls, data masking, and encryption at rest/transit"},
        {"IRES", "Incident Response", "Incident detection, response, recovery, and communication"},
        {"AUDT", "Audit & Logging", "Audit trail, logging, monitoring, and forensic readiness"},
        {"RETN", "Data Retention", "Data retention, archival, and secure deletion policies"},
        {"ENCR", "Encryption", "Cryptographic controls, key management, and certificate lifecycle"},
        {"TPRD", "Third-Party Risk", "Vendor risk assessment, outsourcing controls, and SLA management"},
        {"TRNG", "Training & Awareness", "Security awareness, training programs, and phishing simulations"},
        {"BCM", "Business Continuity", "BCP, DR planning, RTO/RPO targets, and testing"},
        {"MNTR", "Continuous Monitoring", "SOC, SIEM, threat intelligence, and vulnerability management"}
    };

    public RBIComplianceService(RBIDomainRepository repo, EventBus eventBus) {
        this.repo = repo;
        this.eventBus = eventBus;
    }

    /**
     * Initialize 12 RBI domains if not present
     */
    public void initializeDomains() {
        if (repo.count() >= 12) return;
        for (String[] def : DOMAIN_DEFS) {
            if (repo.findByDomainCode(def[0]).isEmpty()) {
                RBIDomain d = new RBIDomain();
                d.setDomainCode(def[0]);
                d.setName(def[1]);
                d.setDescription(def[2]);
                d.setComplianceScore(30.0 + new Random().nextInt(50));
                d.setControlCount(8 + new Random().nextInt(12));
                d.setImplementedCount(d.getControlCount() / 2 + new Random().nextInt(d.getControlCount() / 2));
                d.setMaturityLevel(getMaturityLevel(d.getComplianceScore()));
                d.setRaciResponsible("CISO");
                d.setRaciAccountable("CTO");
                d.setRaciConsulted("DPO, Legal");
                d.setRaciInformed("Board, CEO");
                d.setCreatedAt(Instant.now().toString());
                d.setUpdatedAt(d.getCreatedAt());
                repo.save(d);
            }
        }
    }

    /**
     * Get all 12 domains with scores
     */
    public List<RBIDomain> getDomains() {
        initializeDomains();
        return repo.findAll();
    }

    /**
     * Get RACI matrix
     */
    public List<Map<String, Object>> getRACIMatrix() {
        List<RBIDomain> domains = getDomains();
        List<Map<String, Object>> matrix = new ArrayList<>();
        for (RBIDomain d : domains) {
            Map<String, Object> row = new HashMap<>();
            row.put("domainCode", d.getDomainCode());
            row.put("name", d.getName());
            row.put("responsible", d.getRaciResponsible());
            row.put("accountable", d.getRaciAccountable());
            row.put("consulted", d.getRaciConsulted());
            row.put("informed", d.getRaciInformed());
            matrix.add(row);
        }
        return matrix;
    }

    /**
     * Get overall compliance score
     */
    public Map<String, Object> getOverallScore() {
        List<RBIDomain> domains = getDomains();
        double totalScore = 0;
        int totalControls = 0;
        int implementedControls = 0;

        for (RBIDomain d : domains) {
            totalScore += d.getComplianceScore();
            totalControls += d.getControlCount();
            implementedControls += d.getImplementedCount();
        }

        double avgScore = domains.isEmpty() ? 0 : totalScore / domains.size();

        Map<String, Object> result = new HashMap<>();
        result.put("overallScore", Math.round(avgScore * 10) / 10.0);
        result.put("maturityLevel", getMaturityLevel(avgScore));
        result.put("totalDomains", domains.size());
        result.put("totalControls", totalControls);
        result.put("implementedControls", implementedControls);
        result.put("implementationRate", totalControls > 0 ? Math.round((double)implementedControls / totalControls * 100) : 0);
        result.put("domains", domains);
        result.put("assessedAt", Instant.now().toString());
        return result;
    }

    /**
     * Run assessment — recalculate scores
     */
    public Map<String, Object> runAssessment() {
        List<RBIDomain> domains = getDomains();
        for (RBIDomain d : domains) {
            // Simulate scoring recalculation
            double imp = d.getControlCount() > 0 ? (double)d.getImplementedCount() / d.getControlCount() * 100 : 0;
            d.setComplianceScore(Math.round(imp * 10) / 10.0);
            d.setMaturityLevel(getMaturityLevel(d.getComplianceScore()));
            d.setLastAssessedAt(Instant.now().toString());
            d.setUpdatedAt(d.getLastAssessedAt());
            repo.save(d);
        }

        eventBus.publish(EventBus.RBI_ASSESS, Map.of("assessedAt", Instant.now().toString(), "domains", domains.size()));

        return getOverallScore();
    }

    private String getMaturityLevel(double score) {
        if (score >= 90) return "OPTIMIZED";
        if (score >= 70) return "MANAGED";
        if (score >= 50) return "DEFINED";
        if (score >= 30) return "DEVELOPING";
        return "INITIAL";
    }
}
