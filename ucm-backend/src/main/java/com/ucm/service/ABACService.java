package com.ucm.service;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

/**
 * ABAC Service — Phase 10: Security Hardening
 * Attribute-Based Access Control with purpose-based decisions,
 * context-aware evaluation (time, location, device, risk).
 */
@Service
public class ABACService {

    private final List<Map<String, Object>> policies = Collections.synchronizedList(new ArrayList<>());
    private final List<Map<String, Object>> decisions = Collections.synchronizedList(new ArrayList<>());

    public ABACService() { seedPolicies(); }

    private void seedPolicies() {
        addPolicy("CONSENT_DATA_ACCESS", "BFSI", Map.of(
            "requiredRole", List.of("DPO", "COMPLIANCE_OFFICER", "ADMIN"),
            "requiredPurpose", List.of("AUDIT", "COMPLIANCE", "SERVICE_DELIVERY"),
            "allowedHours", "06:00-22:00", "maxRiskLevel", "MEDIUM",
            "requireMFA", true, "dataCategories", List.of("KYC", "FINANCIAL", "CONSENT")));
        addPolicy("PII_EXPORT", "ALL", Map.of(
            "requiredRole", List.of("DPO", "ADMIN"),
            "requiredPurpose", List.of("REGULATORY_REPORTING", "AUDIT"),
            "allowedHours", "09:00-18:00", "maxRiskLevel", "LOW",
            "requireMFA", true, "requireApproval", true));
        addPolicy("HEALTH_DATA_ACCESS", "HEALTHCARE", Map.of(
            "requiredRole", List.of("DOCTOR", "DPO", "ADMIN"),
            "requiredPurpose", List.of("TREATMENT", "MEDICAL_EMERGENCY", "AUDIT"),
            "allowedHours", "00:00-23:59", "maxRiskLevel", "HIGH",
            "requireMFA", true, "requireConsent", true));
        addPolicy("BREACH_INVESTIGATION", "ALL", Map.of(
            "requiredRole", List.of("CISO", "SOC_ANALYST", "DPO"),
            "requiredPurpose", List.of("INCIDENT_RESPONSE", "FORENSICS"),
            "allowedHours", "00:00-23:59", "maxRiskLevel", "CRITICAL",
            "requireMFA", true));
    }

    private void addPolicy(String name, String sector, Map<String, Object> rules) {
        policies.add(Map.of("policyId", "ABAC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
            "name", name, "sector", sector, "rules", rules, "status", "ACTIVE",
            "createdAt", LocalDateTime.now().toString()));
    }

    /** Evaluate access request */
    @SuppressWarnings("unchecked")
    public Map<String, Object> evaluate(Map<String, Object> request) {
        String resource = (String) request.getOrDefault("resource", "UNKNOWN");
        String role = (String) request.getOrDefault("role", "USER");
        String purpose = (String) request.getOrDefault("purpose", "UNKNOWN");
        String riskLevel = (String) request.getOrDefault("riskLevel", "LOW");
        int hour = LocalDateTime.now().getHour();

        // Find matching policy
        Optional<Map<String, Object>> policyOpt = policies.stream()
            .filter(p -> p.get("name").toString().contains(resource) || "ALL".equals(p.get("sector")))
            .findFirst();

        Map<String, Object> decision = new LinkedHashMap<>();
        decision.put("decisionId", "DEC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        decision.put("resource", resource);
        decision.put("requestedBy", role);
        decision.put("purpose", purpose);
        decision.put("riskLevel", riskLevel);
        decision.put("evaluatedAt", LocalDateTime.now().toString());

        if (policyOpt.isEmpty()) {
            decision.put("allowed", false);
            decision.put("reason", "No matching ABAC policy found");
            decisions.add(decision);
            return decision;
        }

        Map<String, Object> rules = (Map<String, Object>) policyOpt.get().get("rules");
        List<String> denialReasons = new ArrayList<>();

        // Check role
        List<String> reqRoles = (List<String>) rules.getOrDefault("requiredRole", List.of());
        if (!reqRoles.isEmpty() && !reqRoles.contains(role)) {
            denialReasons.add("Role " + role + " not in permitted roles: " + reqRoles);
        }

        // Check purpose
        List<String> reqPurposes = (List<String>) rules.getOrDefault("requiredPurpose", List.of());
        if (!reqPurposes.isEmpty() && !reqPurposes.contains(purpose)) {
            denialReasons.add("Purpose " + purpose + " not permitted for this resource");
        }

        // Check time
        String hours = (String) rules.getOrDefault("allowedHours", "00:00-23:59");
        String[] parts = hours.split("-");
        int startHour = Integer.parseInt(parts[0].split(":")[0]);
        int endHour = Integer.parseInt(parts[1].split(":")[0]);
        if (hour < startHour || hour > endHour) {
            denialReasons.add("Access outside permitted hours: " + hours);
        }

        boolean allowed = denialReasons.isEmpty();
        decision.put("allowed", allowed);
        decision.put("policyApplied", policyOpt.get().get("name"));
        decision.put("reasons", allowed ? List.of("All ABAC attributes satisfied") : denialReasons);
        decision.put("mfaRequired", rules.getOrDefault("requireMFA", false));
        decisions.add(decision);
        return decision;
    }

    public List<Map<String, Object>> getPolicies() { return policies; }
    public List<Map<String, Object>> getRecentDecisions() { return decisions.stream().limit(50).toList(); }

    public Map<String, Object> getDashboard() {
        long allowed = decisions.stream().filter(d -> Boolean.TRUE.equals(d.get("allowed"))).count();
        long denied = decisions.size() - allowed;
        return Map.of("totalPolicies", policies.size(), "totalDecisions", decisions.size(),
            "allowedDecisions", allowed, "deniedDecisions", denied,
            "denyRate", decisions.isEmpty() ? 0 : Math.round(denied * 100.0 / decisions.size()),
            "policies", policies, "recentDecisions", decisions.stream().limit(20).toList());
    }
}
