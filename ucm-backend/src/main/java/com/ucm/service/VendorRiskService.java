package com.ucm.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Vendor Risk Service — RBI Advisory Area 7: Third-Party Risk Management
 * Scores vendors across 5 dimensions, tracks continuous monitoring,
 * and triggers re-assessment based on risk indicators.
 */
@Service
public class VendorRiskService {

    // Vendor registry (in-memory for demo; DB-backed in production)
    private final List<Map<String, Object>> vendors = Collections.synchronizedList(new ArrayList<>());
    private final List<Map<String, Object>> assessments = Collections.synchronizedList(new ArrayList<>());

    // Risk scoring dimensions
    private static final String[] DIMENSIONS = {
        "SECURITY", "PRIVACY", "COMPLIANCE", "SLA_PERFORMANCE", "INCIDENT_HISTORY"
    };

    public VendorRiskService() {
        // Seed demo vendors
        seedVendors();
    }

    private void seedVendors() {
        addVendor("AWS India", "CLOUD_INFRA", "BFSI", Map.of("SECURITY", 92, "PRIVACY", 88, "COMPLIANCE", 90, "SLA_PERFORMANCE", 95, "INCIDENT_HISTORY", 85));
        addVendor("Razorpay", "PAYMENT_GW", "BFSI", Map.of("SECURITY", 85, "PRIVACY", 82, "COMPLIANCE", 88, "SLA_PERFORMANCE", 90, "INCIDENT_HISTORY", 78));
        addVendor("CIBIL", "CREDIT_BUREAU", "BFSI", Map.of("SECURITY", 90, "PRIVACY", 86, "COMPLIANCE", 95, "SLA_PERFORMANCE", 88, "INCIDENT_HISTORY", 92));
        addVendor("Practo Health", "EHR_PROVIDER", "HEALTHCARE", Map.of("SECURITY", 72, "PRIVACY", 68, "COMPLIANCE", 75, "SLA_PERFORMANCE", 80, "INCIDENT_HISTORY", 60));
        addVendor("SendGrid India", "EMAIL_SERVICE", "CROSS_SECTOR", Map.of("SECURITY", 78, "PRIVACY", 70, "COMPLIANCE", 72, "SLA_PERFORMANCE", 92, "INCIDENT_HISTORY", 65));
        addVendor("Airtel Business", "TELECOM_API", "TELECOM", Map.of("SECURITY", 80, "PRIVACY", 76, "COMPLIANCE", 82, "SLA_PERFORMANCE", 85, "INCIDENT_HISTORY", 75));
        addVendor("TCS BaNCS", "CBS_VENDOR", "BFSI", Map.of("SECURITY", 88, "PRIVACY", 84, "COMPLIANCE", 92, "SLA_PERFORMANCE", 86, "INCIDENT_HISTORY", 90));
        addVendor("Freshdesk", "CRM_VENDOR", "CROSS_SECTOR", Map.of("SECURITY", 75, "PRIVACY", 65, "COMPLIANCE", 68, "SLA_PERFORMANCE", 88, "INCIDENT_HISTORY", 55));
    }

    private void addVendor(String name, String category, String sector, Map<String, Integer> scores) {
        String vendorId = "VND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        int overall = scores.values().stream().mapToInt(Integer::intValue).sum() / scores.size();
        String riskLevel = overall >= 85 ? "LOW" : overall >= 70 ? "MEDIUM" : overall >= 50 ? "HIGH" : "CRITICAL";

        Map<String, Object> vendor = new LinkedHashMap<>();
        vendor.put("vendorId", vendorId);
        vendor.put("name", name);
        vendor.put("category", category);
        vendor.put("sector", sector);
        vendor.put("scores", new LinkedHashMap<>(scores));
        vendor.put("overallScore", overall);
        vendor.put("riskLevel", riskLevel);
        vendor.put("status", "ACTIVE");
        vendor.put("lastAssessedAt", LocalDateTime.now().minusDays(new Random().nextInt(30)).toString());
        vendor.put("nextAssessmentDue", LocalDateTime.now().plusDays(90 - new Random().nextInt(30)).toString());
        vendor.put("contractExpiry", LocalDateTime.now().plusMonths(6 + new Random().nextInt(18)).toString());
        vendor.put("dpdpCompliant", overall >= 75);
        vendor.put("createdAt", LocalDateTime.now().toString());
        vendors.add(vendor);
    }

    /** Get all vendors with risk scores */
    public List<Map<String, Object>> getAllVendors() {
        return vendors;
    }

    /** Get vendor by ID */
    public Optional<Map<String, Object>> getVendor(String vendorId) {
        return vendors.stream().filter(v -> vendorId.equals(v.get("vendorId"))).findFirst();
    }

    /** Register a new vendor */
    public Map<String, Object> registerVendor(Map<String, Object> vendorData) {
        String vendorId = "VND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Map<String, Object> vendor = new LinkedHashMap<>();
        vendor.put("vendorId", vendorId);
        vendor.put("name", vendorData.getOrDefault("name", "Unknown Vendor"));
        vendor.put("category", vendorData.getOrDefault("category", "GENERAL"));
        vendor.put("sector", vendorData.getOrDefault("sector", "CROSS_SECTOR"));
        vendor.put("scores", Map.of("SECURITY", 50, "PRIVACY", 50, "COMPLIANCE", 50, "SLA_PERFORMANCE", 50, "INCIDENT_HISTORY", 50));
        vendor.put("overallScore", 50);
        vendor.put("riskLevel", "HIGH");
        vendor.put("status", "PENDING_ASSESSMENT");
        vendor.put("lastAssessedAt", null);
        vendor.put("nextAssessmentDue", LocalDateTime.now().toString());
        vendor.put("dpdpCompliant", false);
        vendor.put("createdAt", LocalDateTime.now().toString());
        vendors.add(vendor);
        return vendor;
    }

    /** Run vendor risk assessment */
    @SuppressWarnings("unchecked")
    public Map<String, Object> assessVendor(String vendorId, Map<String, Integer> scores) {
        Optional<Map<String, Object>> vendorOpt = getVendor(vendorId);
        if (vendorOpt.isEmpty()) return Map.of("error", "Vendor not found");

        Map<String, Object> vendor = vendorOpt.get();
        String assessmentId = "VASMT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Update scores
        Map<String, Integer> updatedScores = new LinkedHashMap<>((Map<String, Integer>) vendor.get("scores"));
        scores.forEach((k, v) -> { if (updatedScores.containsKey(k)) updatedScores.put(k, Math.min(100, Math.max(0, v))); });
        vendor.put("scores", updatedScores);

        int overall = updatedScores.values().stream().mapToInt(Integer::intValue).sum() / updatedScores.size();
        vendor.put("overallScore", overall);
        vendor.put("riskLevel", overall >= 85 ? "LOW" : overall >= 70 ? "MEDIUM" : overall >= 50 ? "HIGH" : "CRITICAL");
        vendor.put("status", "ACTIVE");
        vendor.put("lastAssessedAt", LocalDateTime.now().toString());
        vendor.put("nextAssessmentDue", LocalDateTime.now().plusDays(90).toString());
        vendor.put("dpdpCompliant", overall >= 75);

        Map<String, Object> assessment = new LinkedHashMap<>();
        assessment.put("assessmentId", assessmentId);
        assessment.put("vendorId", vendorId);
        assessment.put("vendorName", vendor.get("name"));
        assessment.put("scores", updatedScores);
        assessment.put("overallScore", overall);
        assessment.put("riskLevel", vendor.get("riskLevel"));
        assessment.put("findings", generateFindings(updatedScores));
        assessment.put("assessedAt", LocalDateTime.now().toString());
        assessments.add(assessment);

        return assessment;
    }

    private List<Map<String, Object>> generateFindings(Map<String, Integer> scores) {
        List<Map<String, Object>> findings = new ArrayList<>();
        scores.forEach((dim, score) -> {
            if (score < 70) {
                String severity = score < 50 ? "CRITICAL" : "HIGH";
                findings.add(Map.of(
                    "dimension", dim, "score", score, "severity", severity,
                    "finding", dim + " score below acceptable threshold",
                    "remediation", "Conduct detailed " + dim.toLowerCase().replace("_", " ") + " review within 30 days"
                ));
            }
        });
        return findings;
    }

    /** Get risk dashboard with heat map data */
    public Map<String, Object> getDashboard() {
        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("totalVendors", vendors.size());
        dashboard.put("byRiskLevel", vendors.stream().collect(Collectors.groupingBy(v -> v.get("riskLevel").toString(), Collectors.counting())));
        dashboard.put("dpdpCompliant", vendors.stream().filter(v -> Boolean.TRUE.equals(v.get("dpdpCompliant"))).count());
        dashboard.put("nonCompliant", vendors.stream().filter(v -> !Boolean.TRUE.equals(v.get("dpdpCompliant"))).count());
        dashboard.put("overdueAssessments", vendors.stream()
            .filter(v -> v.get("nextAssessmentDue") != null && LocalDateTime.parse(v.get("nextAssessmentDue").toString()).isBefore(LocalDateTime.now()))
            .count());
        dashboard.put("averageScore", vendors.stream().mapToInt(v -> (int) v.getOrDefault("overallScore", 0)).average().orElse(0));

        // Heat map data: vendor × dimension
        List<Map<String, Object>> heatMap = new ArrayList<>();
        for (Map<String, Object> vendor : vendors) {
            @SuppressWarnings("unchecked")
            Map<String, Integer> scores = (Map<String, Integer>) vendor.get("scores");
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("vendorName", vendor.get("name"));
            entry.put("vendorId", vendor.get("vendorId"));
            entry.putAll(scores);
            entry.put("overall", vendor.get("overallScore"));
            heatMap.add(entry);
        }
        dashboard.put("heatMap", heatMap);
        dashboard.put("vendors", vendors);
        dashboard.put("recentAssessments", assessments.stream()
            .sorted((a, b) -> b.get("assessedAt").toString().compareTo(a.get("assessedAt").toString()))
            .limit(10).toList());
        return dashboard;
    }
}
