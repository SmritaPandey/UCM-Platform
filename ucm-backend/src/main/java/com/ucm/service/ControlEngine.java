package com.ucm.service;

import com.ucm.sync.EventBus;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Control Engine — Phase 6
 * Control objectives mapped to policies with risk scoring
 */
@Service
public class ControlEngine {

    private final EventBus eventBus;

    // In-memory control registry
    private final List<Map<String, Object>> controls = new ArrayList<>();

    public ControlEngine(EventBus eventBus) {
        this.eventBus = eventBus;
        initializeControls();
    }

    private void initializeControls() {
        addControl("CTRL-001", "Data Collection Consent", "CONSENT", "HIGH", 85, "DPDP-S6", "ISO 27001 A.8");
        addControl("CTRL-002", "Purpose Limitation", "CONSENT", "HIGH", 78, "DPDP-S5", "GDPR Art.5");
        addControl("CTRL-003", "Data Minimization", "DATA_MGMT", "MEDIUM", 72, "DPDP-S4", "ISO 27001 A.8.2");
        addControl("CTRL-004", "Storage Limitation", "DATA_MGMT", "MEDIUM", 65, "DPDP-S8", "ISO 27001 A.8.3");
        addControl("CTRL-005", "Access Control", "SECURITY", "CRITICAL", 90, "DPDP-S8", "ISO 27001 A.9");
        addControl("CTRL-006", "Encryption at Rest", "SECURITY", "CRITICAL", 88, "DPDP-S8", "ISO 27001 A.10");
        addControl("CTRL-007", "Encryption in Transit", "SECURITY", "CRITICAL", 92, "DPDP-S8", "ISO 27001 A.10");
        addControl("CTRL-008", "Breach Notification", "INCIDENT", "CRITICAL", 82, "DPDP-S8(6)", "ISO 27001 A.16");
        addControl("CTRL-009", "Data Erasure", "RIGHTS", "HIGH", 70, "DPDP-S12", "GDPR Art.17");
        addControl("CTRL-010", "Grievance Redressal", "RIGHTS", "HIGH", 75, "DPDP-S13", "DPDP-S13");
        addControl("CTRL-011", "DPO Appointment", "GOVERNANCE", "MEDIUM", 95, "DPDP-S8(7)", "GDPR Art.37");
        addControl("CTRL-012", "Regular Audit", "GOVERNANCE", "HIGH", 68, "DPDP-S8(4)", "ISO 27001 A.18");
        addControl("CTRL-013", "Cross-Border Transfer", "DATA_MGMT", "HIGH", 60, "DPDP-S16", "GDPR Art.46");
        addControl("CTRL-014", "Child Data Protection", "CONSENT", "CRITICAL", 55, "DPDP-S9", "GDPR Art.8");
        addControl("CTRL-015", "Impact Assessment", "GOVERNANCE", "HIGH", 50, "DPDP-S8(8)", "GDPR Art.35");
        addControl("CTRL-016", "Vendor Risk Assessment", "GOVERNANCE", "MEDIUM", 62, "DPDP-S8", "ISO 31000");
        addControl("CTRL-017", "Data Lineage Tracking", "DATA_MGMT", "MEDIUM", 45, "DPDP-S17", "ISO 27001 A.8");
        addControl("CTRL-018", "Voice Consent Audit", "CONSENT", "HIGH", 80, "DPDP-S6(3)", "Custom");
        addControl("CTRL-019", "Multi-Language Compliance", "CONSENT", "MEDIUM", 85, "DPDP-S6(1)", "Custom");
        addControl("CTRL-020", "Immutable Audit Trail", "GOVERNANCE", "CRITICAL", 88, "DPDP-S8(4)", "ISO 27001 A.12");
    }

    private void addControl(String id, String name, String category, String risk, int score, String dpdp, String iso) {
        Map<String, Object> ctrl = new LinkedHashMap<>();
        ctrl.put("controlId", id);
        ctrl.put("name", name);
        ctrl.put("category", category);
        ctrl.put("riskLevel", risk);
        ctrl.put("effectivenessScore", score);
        ctrl.put("dpdpMapping", dpdp);
        ctrl.put("isoMapping", iso);
        ctrl.put("status", score >= 70 ? "EFFECTIVE" : score >= 50 ? "PARTIALLY_EFFECTIVE" : "INEFFECTIVE");
        controls.add(ctrl);
    }

    /**
     * Get all controls
     */
    public List<Map<String, Object>> getAllControls() { return controls; }

    /**
     * Get controls by category
     */
    public List<Map<String, Object>> getByCategory(String category) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> c : controls) {
            if (category.equals(c.get("category"))) result.add(c);
        }
        return result;
    }

    /**
     * Get risk scoring summary
     */
    public Map<String, Object> getRiskSummary() {
        int total = controls.size();
        long critical = controls.stream().filter(c -> "CRITICAL".equals(c.get("riskLevel"))).count();
        long high = controls.stream().filter(c -> "HIGH".equals(c.get("riskLevel"))).count();
        long medium = controls.stream().filter(c -> "MEDIUM".equals(c.get("riskLevel"))).count();

        double avgScore = controls.stream()
            .mapToInt(c -> (int) c.get("effectivenessScore"))
            .average().orElse(0);

        long effective = controls.stream().filter(c -> "EFFECTIVE".equals(c.get("status"))).count();
        long partial = controls.stream().filter(c -> "PARTIALLY_EFFECTIVE".equals(c.get("status"))).count();
        long ineffective = controls.stream().filter(c -> "INEFFECTIVE".equals(c.get("status"))).count();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalControls", total);
        summary.put("criticalRisk", critical);
        summary.put("highRisk", high);
        summary.put("mediumRisk", medium);
        summary.put("averageEffectiveness", Math.round(avgScore * 10) / 10.0);
        summary.put("effectiveControls", effective);
        summary.put("partiallyEffective", partial);
        summary.put("ineffectiveControls", ineffective);
        summary.put("controls", controls);
        return summary;
    }

    /**
     * Get risk matrix (inherent × likelihood = residual)
     */
    public List<Map<String, Object>> getRiskMatrix() {
        List<Map<String, Object>> matrix = new ArrayList<>();
        Random rng = new Random(42);
        for (Map<String, Object> c : controls) {
            Map<String, Object> entry = new HashMap<>(c);
            int inherent = "CRITICAL".equals(c.get("riskLevel")) ? 5 : "HIGH".equals(c.get("riskLevel")) ? 4 : 3;
            int likelihood = 1 + rng.nextInt(5);
            int residual = Math.max(1, inherent - ((int) c.get("effectivenessScore") / 25));
            entry.put("inherentRisk", inherent);
            entry.put("likelihood", likelihood);
            entry.put("residualRisk", residual);
            entry.put("riskScore", residual * likelihood);
            matrix.add(entry);
        }
        return matrix;
    }
}
