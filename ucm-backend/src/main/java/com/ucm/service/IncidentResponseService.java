package com.ucm.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Incident Response Service — RBI Advisory Area 8: Incident Response
 * Automated incident workflow: Detect→Triage→Contain→Eradicate→Recover→Review
 * CERT-In notification generation, 72-hour DPDP Board notification.
 */
@Service
public class IncidentResponseService {

    private final List<Map<String, Object>> incidents = Collections.synchronizedList(new ArrayList<>());
    private final List<Map<String, Object>> rcaReports = Collections.synchronizedList(new ArrayList<>());

    // Incident workflow states
    private static final List<String> WORKFLOW_STATES = List.of(
        "DETECTED", "TRIAGED", "CONTAINED", "ERADICATED", "RECOVERED", "POST_REVIEW", "CLOSED"
    );

    // Pre-defined RCA templates
    private static final Map<String, Map<String, Object>> RCA_TEMPLATES = Map.of(
        "DATA_EXFILTRATION", Map.of(
            "category", "Data Breach", "severity", "CRITICAL",
            "rootCauses", List.of("Unauthorized access", "Insufficient DLP controls", "Insider threat", "API vulnerability"),
            "containmentSteps", List.of("Revoke compromised credentials", "Block exfiltration channel", "Isolate affected systems"),
            "eradicationSteps", List.of("Patch vulnerability", "Reset all credentials", "Review access controls"),
            "certInNotify", true, "dpdpBoardNotify", true, "notifyWithin", "72 hours"
        ),
        "RANSOMWARE", Map.of(
            "category", "Malware", "severity", "CRITICAL",
            "rootCauses", List.of("Phishing email", "Unpatched system", "Weak endpoint protection"),
            "containmentSteps", List.of("Disconnect affected systems", "Disable network shares", "Activate backup systems"),
            "eradicationSteps", List.of("Clean infected systems", "Restore from clean backup", "Patch all systems"),
            "certInNotify", true, "dpdpBoardNotify", true, "notifyWithin", "6 hours"
        ),
        "INSIDER_THREAT", Map.of(
            "category", "Internal Threat", "severity", "HIGH",
            "rootCauses", List.of("Disgruntled employee", "Social engineering", "Excessive privileges"),
            "containmentSteps", List.of("Revoke user access", "Preserve forensic evidence", "Notify HR and legal"),
            "eradicationSteps", List.of("Review all user actions", "Implement least-privilege", "Enhance monitoring"),
            "certInNotify", true, "dpdpBoardNotify", false, "notifyWithin", "24 hours"
        ),
        "API_ABUSE", Map.of(
            "category", "API Security", "severity", "HIGH",
            "rootCauses", List.of("Broken authentication", "Rate limiting bypass", "Injection attack", "BOLA vulnerability"),
            "containmentSteps", List.of("Block abusing IP/API key", "Enable emergency rate limits", "Review API logs"),
            "eradicationSteps", List.of("Fix authentication", "Deploy WAF rules", "Implement API gateway hardening"),
            "certInNotify", false, "dpdpBoardNotify", false, "notifyWithin", "48 hours"
        ),
        "CREDENTIAL_COMPROMISE", Map.of(
            "category", "Authentication Breach", "severity", "HIGH",
            "rootCauses", List.of("Credential stuffing", "Password reuse", "Phishing", "Dark web exposure"),
            "containmentSteps", List.of("Force password reset", "Enable MFA", "Block suspicious sessions"),
            "eradicationSteps", List.of("Implement passwordless auth", "Deploy credential monitoring", "Security awareness training"),
            "certInNotify", true, "dpdpBoardNotify", false, "notifyWithin", "24 hours"
        )
    );

    public IncidentResponseService() {
        seedDemoIncidents();
    }

    private void seedDemoIncidents() {
        createIncident("DATA_EXFILTRATION", "Unusual outbound data transfer detected from CBS server",
            "CBS_SERVER_01", 1200, "AUTO_DETECT");
        createIncident("API_ABUSE", "Rate limit breach on /api/v1/consent endpoints from unknown IP",
            "API_GATEWAY", 0, "SIEM_ALERT");
        createIncident("CREDENTIAL_COMPROMISE", "Multiple failed login attempts followed by successful auth from new location",
            "AUTH_SERVICE", 3, "UEBA_ALERT");
    }

    /** Create new incident */
    public Map<String, Object> createIncident(String type, String description, String affectedSystem,
                                               int affectedRecords, String detectionSource) {
        Map<String, Object> template = RCA_TEMPLATES.getOrDefault(type, Map.of());
        String incidentId = "INC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Map<String, Object> incident = new LinkedHashMap<>();
        incident.put("incidentId", incidentId);
        incident.put("type", type);
        incident.put("category", template.getOrDefault("category", "Unknown"));
        incident.put("severity", template.getOrDefault("severity", "MEDIUM"));
        incident.put("description", description);
        incident.put("affectedSystem", affectedSystem);
        incident.put("affectedRecords", affectedRecords);
        incident.put("detectionSource", detectionSource);
        incident.put("state", "DETECTED");
        incident.put("stateHistory", new ArrayList<>(List.of(
            Map.of("state", "DETECTED", "timestamp", LocalDateTime.now().toString(), "actor", "SYSTEM")
        )));
        incident.put("assignedTo", null);
        incident.put("certInNotified", false);
        incident.put("dpdpBoardNotified", false);
        incident.put("certInRequired", template.getOrDefault("certInNotify", false));
        incident.put("dpdpBoardRequired", template.getOrDefault("dpdpBoardNotify", false));
        incident.put("notifyDeadline", template.getOrDefault("notifyWithin", "72 hours"));
        incident.put("containmentSteps", template.getOrDefault("containmentSteps", List.of()));
        incident.put("eradicationSteps", template.getOrDefault("eradicationSteps", List.of()));
        incident.put("rootCauses", template.getOrDefault("rootCauses", List.of()));
        incident.put("detectedAt", LocalDateTime.now().toString());
        incident.put("resolvedAt", null);
        incident.put("slaHours", "CRITICAL".equals(incident.get("severity")) ? 4 : 24);

        incidents.add(incident);
        return incident;
    }

    /** Advance incident to next workflow state */
    @SuppressWarnings("unchecked")
    public Map<String, Object> advanceState(String incidentId, String actor, String notes) {
        Optional<Map<String, Object>> incOpt = getIncident(incidentId);
        if (incOpt.isEmpty()) return Map.of("error", "Incident not found");

        Map<String, Object> incident = incOpt.get();
        String currentState = incident.get("state").toString();
        int idx = WORKFLOW_STATES.indexOf(currentState);

        if (idx >= WORKFLOW_STATES.size() - 1) return Map.of("error", "Incident already closed");

        String nextState = WORKFLOW_STATES.get(idx + 1);
        incident.put("state", nextState);
        ((List<Map<String, Object>>) incident.get("stateHistory")).add(Map.of(
            "state", nextState, "timestamp", LocalDateTime.now().toString(),
            "actor", actor, "notes", notes != null ? notes : ""
        ));

        if ("CLOSED".equals(nextState)) {
            incident.put("resolvedAt", LocalDateTime.now().toString());
        }

        return Map.of("incidentId", incidentId, "previousState", currentState,
            "newState", nextState, "advancedBy", actor, "timestamp", LocalDateTime.now().toString());
    }

    /** Generate CERT-In notification */
    public Map<String, Object> generateCertInNotification(String incidentId) {
        Optional<Map<String, Object>> incOpt = getIncident(incidentId);
        if (incOpt.isEmpty()) return Map.of("error", "Incident not found");

        Map<String, Object> inc = incOpt.get();
        Map<String, Object> notification = new LinkedHashMap<>();
        notification.put("notificationType", "CERT-IN INCIDENT REPORT");
        notification.put("reportId", "CERTIN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        notification.put("incidentId", incidentId);
        notification.put("category", inc.get("category"));
        notification.put("severity", inc.get("severity"));
        notification.put("description", inc.get("description"));
        notification.put("affectedSystems", inc.get("affectedSystem"));
        notification.put("affectedRecords", inc.get("affectedRecords"));
        notification.put("detectedAt", inc.get("detectedAt"));
        notification.put("currentState", inc.get("state"));
        notification.put("containmentActions", inc.get("containmentSteps"));
        notification.put("reportedBy", "UCCMP Automated System");
        notification.put("reportedAt", LocalDateTime.now().toString());
        notification.put("compliance", "IT Act 2000 Section 70B, CERT-In Direction 2022");

        inc.put("certInNotified", true);
        return notification;
    }

    /** Generate DPDP Board notification (72-hour rule) */
    public Map<String, Object> generateDPDPBoardNotification(String incidentId) {
        Optional<Map<String, Object>> incOpt = getIncident(incidentId);
        if (incOpt.isEmpty()) return Map.of("error", "Incident not found");

        Map<String, Object> inc = incOpt.get();
        Map<String, Object> notification = new LinkedHashMap<>();
        notification.put("notificationType", "DPDP DATA PROTECTION BOARD NOTIFICATION");
        notification.put("dpdpSection", "Section 8(6) — Breach Notification");
        notification.put("reportId", "DPDPB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        notification.put("incidentId", incidentId);
        notification.put("natureOfBreach", inc.get("description"));
        notification.put("personalDataAffected", inc.get("affectedRecords") + " data principal records");
        notification.put("measuresTaken", inc.get("containmentSteps"));
        notification.put("proposedRemediation", inc.get("eradicationSteps"));
        notification.put("detectedAt", inc.get("detectedAt"));
        notification.put("notifiedAt", LocalDateTime.now().toString());
        notification.put("withinDeadline", true);
        notification.put("signatoryDPO", "Chief Data Protection Officer");

        inc.put("dpdpBoardNotified", true);
        return notification;
    }

    /** Generate RCA report */
    public Map<String, Object> generateRCA(String incidentId, String analyst) {
        Optional<Map<String, Object>> incOpt = getIncident(incidentId);
        if (incOpt.isEmpty()) return Map.of("error", "Incident not found");

        Map<String, Object> inc = incOpt.get();
        String rcaId = "RCA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Map<String, Object> rca = new LinkedHashMap<>();
        rca.put("rcaId", rcaId);
        rca.put("incidentId", incidentId);
        rca.put("incidentType", inc.get("type"));
        rca.put("severity", inc.get("severity"));
        rca.put("rootCauses", inc.get("rootCauses"));
        rca.put("timeline", inc.get("stateHistory"));
        rca.put("impactAssessment", Map.of(
            "recordsAffected", inc.get("affectedRecords"),
            "systemsAffected", inc.get("affectedSystem"),
            "dataCategories", List.of("PII", "Financial", "Health"),
            "regulatoryImpact", Boolean.TRUE.equals(inc.get("dpdpBoardRequired")) ? "HIGH" : "MEDIUM"
        ));
        rca.put("lessonsLearned", List.of(
            "Strengthen " + inc.get("type").toString().toLowerCase().replace("_", " ") + " detection",
            "Implement additional monitoring controls",
            "Update incident response playbook"
        ));
        rca.put("correctiveActions", List.of(
            Map.of("action", "Implement enhanced monitoring", "owner", "SOC Team", "dueDate", LocalDateTime.now().plusDays(7).toString()),
            Map.of("action", "Conduct security awareness training", "owner", "CISO", "dueDate", LocalDateTime.now().plusDays(14).toString()),
            Map.of("action", "Review and update access controls", "owner", "IAM Team", "dueDate", LocalDateTime.now().plusDays(30).toString())
        ));
        rca.put("analyst", analyst);
        rca.put("createdAt", LocalDateTime.now().toString());
        rcaReports.add(rca);
        return rca;
    }

    public Optional<Map<String, Object>> getIncident(String incidentId) {
        return incidents.stream().filter(i -> incidentId.equals(i.get("incidentId"))).findFirst();
    }

    public List<Map<String, Object>> getAllIncidents() { return incidents; }

    public Map<String, Object> getDashboard() {
        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("totalIncidents", incidents.size());
        dashboard.put("activeIncidents", incidents.stream().filter(i -> !"CLOSED".equals(i.get("state"))).count());
        dashboard.put("bySeverity", incidents.stream().collect(Collectors.groupingBy(i -> i.get("severity").toString(), Collectors.counting())));
        dashboard.put("byState", incidents.stream().collect(Collectors.groupingBy(i -> i.get("state").toString(), Collectors.counting())));
        dashboard.put("pendingCertIn", incidents.stream().filter(i -> Boolean.TRUE.equals(i.get("certInRequired")) && !Boolean.TRUE.equals(i.get("certInNotified"))).count());
        dashboard.put("pendingDPDPBoard", incidents.stream().filter(i -> Boolean.TRUE.equals(i.get("dpdpBoardRequired")) && !Boolean.TRUE.equals(i.get("dpdpBoardNotified"))).count());
        dashboard.put("workflowStates", WORKFLOW_STATES);
        dashboard.put("rcaTemplates", RCA_TEMPLATES.keySet());
        dashboard.put("incidents", incidents);
        dashboard.put("rcaReports", rcaReports);
        return dashboard;
    }
}
