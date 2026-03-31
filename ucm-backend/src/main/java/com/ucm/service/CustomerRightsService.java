package com.ucm.service;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Customer Rights Service — RBI Area 10 + DPDP Section 8
 * Data principal rights: Access/Correction/Deletion/Portability.
 * 30-day SLA tracking per DPDP Act.
 */
@Service
public class CustomerRightsService {

    private final List<Map<String, Object>> requests = Collections.synchronizedList(new ArrayList<>());
    private static final List<String> RIGHT_TYPES = List.of(
        "ACCESS", "CORRECTION", "DELETION", "PORTABILITY", "RESTRICT_PROCESSING", "OBJECT_PROFILING"
    );
    private static final List<String> STATES = List.of("SUBMITTED", "ACKNOWLEDGED", "IN_PROGRESS", "COMPLETED", "REJECTED");

    public CustomerRightsService() {
        // Seed demo requests
        createRequest("ACCESS", 1001L, "Request copy of all personal data held", "BFSI");
        createRequest("DELETION", 1002L, "Delete marketing consent and related data", "E_COMMERCE");
        createRequest("CORRECTION", 1003L, "Update incorrect address in health records", "HEALTHCARE");
        createRequest("PORTABILITY", 1004L, "Transfer financial data to new bank", "BFSI");
    }

    public Map<String, Object> createRequest(String rightType, Long principalId, String description, String sector) {
        String requestId = "RREQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("requestId", requestId);
        req.put("rightType", rightType);
        req.put("principalId", principalId);
        req.put("description", description);
        req.put("sector", sector);
        req.put("state", "SUBMITTED");
        req.put("dpdpSection", getDPDPSection(rightType));
        req.put("slaDeadline", LocalDateTime.now().plusDays(30).toString());
        req.put("slaDaysRemaining", 30);
        req.put("assignedTo", null);
        req.put("submittedAt", LocalDateTime.now().toString());
        req.put("completedAt", null);
        req.put("stateHistory", new ArrayList<>(List.of(Map.of(
            "state", "SUBMITTED", "timestamp", LocalDateTime.now().toString()
        ))));
        requests.add(req);
        return req;
    }

    private String getDPDPSection(String rightType) {
        return switch (rightType) {
            case "ACCESS" -> "Section 11 — Right to Information";
            case "CORRECTION" -> "Section 12 — Right to Correction";
            case "DELETION" -> "Section 8(7) — Right to Erasure";
            case "PORTABILITY" -> "Section 8 — Data Portability";
            case "RESTRICT_PROCESSING" -> "Section 6(4) — Right to Withdraw";
            case "OBJECT_PROFILING" -> "Section 12 — Right to Object";
            default -> "DPDP Act 2023";
        };
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> advanceState(String requestId, String actor, String notes) {
        Optional<Map<String, Object>> reqOpt = requests.stream()
            .filter(r -> requestId.equals(r.get("requestId"))).findFirst();
        if (reqOpt.isEmpty()) return Map.of("error", "Request not found");

        Map<String, Object> req = reqOpt.get();
        int idx = STATES.indexOf(req.get("state").toString());
        if (idx >= STATES.size() - 2) return Map.of("error", "Request already finalized");

        String next = STATES.get(idx + 1);
        req.put("state", next);
        ((List<Map<String, Object>>) req.get("stateHistory")).add(Map.of(
            "state", next, "timestamp", LocalDateTime.now().toString(), "actor", actor, "notes", notes != null ? notes : ""
        ));
        if ("COMPLETED".equals(next)) req.put("completedAt", LocalDateTime.now().toString());
        return Map.of("requestId", requestId, "newState", next, "advancedBy", actor);
    }

    public List<Map<String, Object>> getAllRequests() { return requests; }
    public List<String> getRightTypes() { return RIGHT_TYPES; }

    public Map<String, Object> getDashboard() {
        long total = requests.size();
        long open = requests.stream().filter(r -> !"COMPLETED".equals(r.get("state")) && !"REJECTED".equals(r.get("state"))).count();
        long completed = requests.stream().filter(r -> "COMPLETED".equals(r.get("state"))).count();
        long overdue = requests.stream().filter(r -> {
            if ("COMPLETED".equals(r.get("state")) || "REJECTED".equals(r.get("state"))) return false;
            return r.get("slaDeadline") != null && LocalDateTime.parse(r.get("slaDeadline").toString()).isBefore(LocalDateTime.now());
        }).count();

        return Map.of("totalRequests", total, "openRequests", open, "completedRequests", completed,
            "overdueRequests", overdue, "slaCompliance", total == 0 ? 100 : Math.round((total - overdue) * 100.0 / total),
            "rightTypes", RIGHT_TYPES, "requests", requests);
    }
}
