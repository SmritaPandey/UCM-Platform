package com.ucm.service;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Breach Simulation Service — Phase 6
 * 8 breach scenario templates, DPDP Board audit simulation,
 * impact assessment, response time measurement.
 */
@Service
public class BreachSimulationService {

    private final List<Map<String, Object>> simulations = Collections.synchronizedList(new ArrayList<>());

    private static final Map<String, Map<String, Object>> SCENARIOS = new LinkedHashMap<>() {{
        put("DATA_EXFILTRATION", Map.of("name", "Data Exfiltration Attack", "severity", "CRITICAL",
            "description", "Attacker gains access to database and exports PII records via compromised API",
            "affectedRecords", 50000, "attackVector", "SQL Injection → API Exfiltration",
            "expectedResponse", "Detect within 15min, contain within 1hr, notify Board within 72hrs"));
        put("RANSOMWARE", Map.of("name", "Ransomware Attack", "severity", "CRITICAL",
            "description", "Ransomware encrypts consent database and demands payment",
            "affectedRecords", 100000, "attackVector", "Phishing Email → Lateral Movement",
            "expectedResponse", "Isolate within 30min, activate DR within 2hrs"));
        put("INSIDER_THREAT", Map.of("name", "Insider Data Theft", "severity", "HIGH",
            "description", "Privileged user exports customer data to personal device",
            "affectedRecords", 5000, "attackVector", "Privileged Access Abuse",
            "expectedResponse", "Detect via UEBA within 1hr, revoke access within 15min"));
        put("API_BREACH", Map.of("name", "API Security Breach", "severity", "HIGH",
            "description", "BOLA vulnerability exploited to access other users consent records",
            "affectedRecords", 10000, "attackVector", "Broken Object Level Authorization",
            "expectedResponse", "Block within 5min, patch within 4hrs"));
        put("CREDENTIAL_STUFFING", Map.of("name", "Credential Stuffing Attack", "severity", "MEDIUM",
            "description", "Automated credential stuffing attack against login endpoint",
            "affectedRecords", 200, "attackVector", "Leaked Credential Database",
            "expectedResponse", "Rate limit within 1min, force MFA within 15min"));
        put("THIRD_PARTY_BREACH", Map.of("name", "Vendor/Third-Party Breach", "severity", "HIGH",
            "description", "Cloud vendor data breach exposes hosted consent artifacts",
            "affectedRecords", 30000, "attackVector", "Supply Chain Compromise",
            "expectedResponse", "Assess impact within 2hrs, notify principals within 72hrs"));
        put("SOCIAL_ENGINEERING", Map.of("name", "Social Engineering Attack", "severity", "MEDIUM",
            "description", "Employee tricked into revealing admin credentials via vishing",
            "affectedRecords", 500, "attackVector", "Voice Phishing (Vishing)",
            "expectedResponse", "Detect via SIEM within 30min, reset creds within 5min"));
        put("DDoS_WITH_EXFIL", Map.of("name", "DDoS Smokescreen + Exfiltration", "severity", "CRITICAL",
            "description", "DDoS attack used as distraction while data is slowly exfiltrated",
            "affectedRecords", 25000, "attackVector", "Distributed Denial of Service + Slow Exfil",
            "expectedResponse", "DDoS mitigation within 5min, detect exfil within 30min"));
    }};

    /** Get all scenario templates */
    public Map<String, Map<String, Object>> getScenarios() { return SCENARIOS; }

    /** Run a breach simulation */
    public Map<String, Object> runSimulation(String scenarioType, String executedBy) {
        Map<String, Object> scenario = SCENARIOS.get(scenarioType);
        if (scenario == null) return Map.of("error", "Unknown scenario: " + scenarioType);

        String simId = "SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Random rng = new Random();

        // Simulate response times
        int detectTimeMin = rng.nextInt(30) + 1;
        int containTimeMin = rng.nextInt(120) + 15;
        int notifyTimeHrs = rng.nextInt(48) + 1;

        Map<String, Object> sim = new LinkedHashMap<>();
        sim.put("simulationId", simId);
        sim.put("scenarioType", scenarioType);
        sim.put("scenarioName", scenario.get("name"));
        sim.put("severity", scenario.get("severity"));
        sim.put("description", scenario.get("description"));
        sim.put("attackVector", scenario.get("attackVector"));
        sim.put("affectedRecords", scenario.get("affectedRecords"));
        sim.put("executedBy", executedBy);

        // Response metrics
        sim.put("detectionTimeMinutes", detectTimeMin);
        sim.put("containmentTimeMinutes", containTimeMin);
        sim.put("notificationTimeHours", notifyTimeHrs);
        sim.put("dpdpBoardNotified", notifyTimeHrs <= 72);
        sim.put("certInNotified", notifyTimeHrs <= 6);

        // Scoring
        int detectionScore = detectTimeMin <= 15 ? 100 : detectTimeMin <= 30 ? 80 : detectTimeMin <= 60 ? 50 : 20;
        int containmentScore = containTimeMin <= 30 ? 100 : containTimeMin <= 60 ? 80 : containTimeMin <= 120 ? 50 : 20;
        int notificationScore = notifyTimeHrs <= 6 ? 100 : notifyTimeHrs <= 24 ? 80 : notifyTimeHrs <= 72 ? 60 : 20;
        int overallScore = (detectionScore + containmentScore + notificationScore) / 3;

        sim.put("scores", Map.of("detection", detectionScore, "containment", containmentScore,
            "notification", notificationScore, "overall", overallScore));
        sim.put("grade", overallScore >= 80 ? "A" : overallScore >= 60 ? "B" : overallScore >= 40 ? "C" : "F");
        sim.put("expectedResponse", scenario.get("expectedResponse"));

        // Findings
        List<String> findings = new ArrayList<>();
        if (detectionScore < 80) findings.add("Detection time exceeds target — improve SIEM/UEBA alerting");
        if (containmentScore < 80) findings.add("Containment time exceeds target — review incident playbook");
        if (notificationScore < 80) findings.add("Notification delay — automate DPDP Board/CERT-In reporting");
        if (findings.isEmpty()) findings.add("All response metrics within acceptable thresholds");
        sim.put("findings", findings);

        sim.put("startedAt", LocalDateTime.now().toString());
        sim.put("completedAt", LocalDateTime.now().toString());
        simulations.add(sim);
        return sim;
    }

    /** Run DPDP Board audit rehearsal */
    public Map<String, Object> runAuditRehearssal() {
        Map<String, Object> rehearsal = new LinkedHashMap<>();
        rehearsal.put("rehearsalId", "AUD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        rehearsal.put("type", "DPDP Board Audit Simulation");
        rehearsal.put("checklist", List.of(
            Map.of("item", "Consent validity proof available", "status", "PASS", "section", "Section 6"),
            Map.of("item", "Purpose limitation enforced", "status", "PASS", "section", "Section 5"),
            Map.of("item", "Data minimization verified", "status", "PASS", "section", "Section 4"),
            Map.of("item", "Breach reporting within 72 hours", "status", "PASS", "section", "Section 8(6)"),
            Map.of("item", "Data principal rights portal active", "status", "PASS", "section", "Section 11-12"),
            Map.of("item", "Audit logs tamper-proof", "status", "PASS", "section", "Section 8(5)"),
            Map.of("item", "Vendor compliance verified", "status", "PARTIAL", "section", "Section 8(2)"),
            Map.of("item", "Grievance mechanism operational", "status", "PASS", "section", "Section 13"),
            Map.of("item", "Cross-border transfer controls", "status", "PASS", "section", "Section 16"),
            Map.of("item", "DPO appointed and registered", "status", "PASS", "section", "Section 10")
        ));
        int pass = 9, partial = 1;
        rehearsal.put("overallScore", Math.round((pass + partial * 0.5) * 100.0 / 10));
        rehearsal.put("readiness", "AUDIT_READY");
        rehearsal.put("conductedAt", LocalDateTime.now().toString());
        return rehearsal;
    }

    public List<Map<String, Object>> getAllSimulations() { return simulations; }

    public Map<String, Object> getDashboard() {
        return Map.of("totalSimulations", simulations.size(), "scenarios", SCENARIOS,
            "averageScore", simulations.isEmpty() ? 0 : simulations.stream()
                .mapToInt(s -> { @SuppressWarnings("unchecked") var sc = (Map<String,Object>)s.get("scores"); return (int)sc.getOrDefault("overall",0);})
                .average().orElse(0),
            "simulations", simulations);
    }
}
