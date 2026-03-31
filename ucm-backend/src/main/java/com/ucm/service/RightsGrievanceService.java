package com.ucm.service;

import com.ucm.model.RightsRequest;
import com.ucm.model.Grievance;
import com.ucm.repository.RightsRequestRepository;
import com.ucm.repository.GrievanceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Data Principal Rights & Grievance Redressal Service
 * Manages access/correct/erase/withdraw requests and grievance lifecycle.
 * Includes AI-based grievance classification and SLA tracking.
 */
@Service
public class RightsGrievanceService {

    private final RightsRequestRepository rightsRepo;
    private final GrievanceRepository grievanceRepo;
    private final AuditService auditService;

    private static final int SLA_DAYS = 30; // DPDP mandates response within reasonable time
    private static final DateTimeFormatter DTF = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public RightsGrievanceService(RightsRequestRepository rightsRepo,
                                   GrievanceRepository grievanceRepo,
                                   AuditService auditService) {
        this.rightsRepo = rightsRepo;
        this.grievanceRepo = grievanceRepo;
        this.auditService = auditService;
    }

    // ============== RIGHTS REQUESTS ==============

    public RightsRequest submitRightsRequest(RightsRequest request) {
        request.setRequestId("RR-" + UUID.randomUUID().toString().substring(0, 8));
        request.setStatus("SUBMITTED");
        request.setCreatedAt(LocalDateTime.now().format(DTF));
        request.setUpdatedAt(request.getCreatedAt());
        request.setSlaDeadline(LocalDateTime.now().plusDays(SLA_DAYS).format(DTF));

        RightsRequest saved = rightsRepo.save(request);
        auditService.log("RIGHTS_REQUEST", saved.getRequestId(), "SUBMITTED",
                "PRINCIPAL", String.valueOf(request.getPrincipalId()),
                String.format("{\"rightType\":\"%s\"}", request.getRightType()));
        return saved;
    }

    public RightsRequest acknowledgeRequest(String requestId) {
        return updateRequestStatus(requestId, "ACKNOWLEDGED");
    }

    public RightsRequest processRequest(String requestId) {
        return updateRequestStatus(requestId, "IN_PROGRESS");
    }

    public RightsRequest completeRequest(String requestId, String response) {
        RightsRequest req = rightsRepo.findByRequestId(requestId)
                .orElseThrow(() -> new RuntimeException("Rights request not found: " + requestId));
        req.setStatus("COMPLETED");
        req.setResponse(response);
        req.setCompletedAt(LocalDateTime.now().format(DTF));
        req.setUpdatedAt(LocalDateTime.now().format(DTF));

        auditService.log("RIGHTS_REQUEST", requestId, "COMPLETED", "SYSTEM", "SYSTEM",
                String.format("{\"response\":\"%s\"}", response));
        return rightsRepo.save(req);
    }

    public RightsRequest rejectRequest(String requestId, String reason) {
        RightsRequest req = rightsRepo.findByRequestId(requestId)
                .orElseThrow(() -> new RuntimeException("Rights request not found: " + requestId));
        req.setStatus("REJECTED");
        req.setResponse(reason);
        req.setUpdatedAt(LocalDateTime.now().format(DTF));
        return rightsRepo.save(req);
    }

    public List<RightsRequest> getRightsByPrincipal(Long principalId) {
        return rightsRepo.findByPrincipalId(principalId);
    }

    public List<RightsRequest> getAllRequests() {
        return rightsRepo.findAll();
    }

    private RightsRequest updateRequestStatus(String requestId, String status) {
        RightsRequest req = rightsRepo.findByRequestId(requestId)
                .orElseThrow(() -> new RuntimeException("Rights request not found: " + requestId));
        req.setStatus(status);
        req.setUpdatedAt(LocalDateTime.now().format(DTF));
        auditService.log("RIGHTS_REQUEST", requestId, status, "SYSTEM", "SYSTEM", null);
        return rightsRepo.save(req);
    }

    // ============== GRIEVANCE REDRESSAL ==============

    public Grievance submitGrievance(Grievance grievance) {
        grievance.setGrievanceId("GRV-" + UUID.randomUUID().toString().substring(0, 8));
        grievance.setStatus("OPEN");
        grievance.setCreatedAt(LocalDateTime.now().format(DTF));
        grievance.setUpdatedAt(grievance.getCreatedAt());
        grievance.setSlaDeadline(LocalDateTime.now().plusDays(SLA_DAYS).format(DTF));

        // AI classification
        Map<String, Object> aiResult = classifyGrievance(grievance.getDescription());
        grievance.setAiClassification((String) aiResult.get("classification"));
        grievance.setAiConfidence((Double) aiResult.get("confidence"));
        grievance.setPriority((String) aiResult.get("priority"));

        Grievance saved = grievanceRepo.save(grievance);
        auditService.log("GRIEVANCE", saved.getGrievanceId(), "FILED",
                "PRINCIPAL", String.valueOf(grievance.getPrincipalId()),
                String.format("{\"category\":\"%s\",\"aiClassification\":\"%s\"}",
                        grievance.getCategory(), grievance.getAiClassification()));
        return saved;
    }

    public Grievance escalateToDpo(String grievanceId, String reason) {
        return escalateGrievance(grievanceId, "ESCALATED_DPO", reason);
    }

    public Grievance escalateToRegulator(String grievanceId, String reason) {
        return escalateGrievance(grievanceId, "ESCALATED_REGULATOR", reason);
    }

    public Grievance resolveGrievance(String grievanceId, String resolution) {
        Grievance g = grievanceRepo.findByGrievanceId(grievanceId)
                .orElseThrow(() -> new RuntimeException("Grievance not found: " + grievanceId));
        g.setStatus("RESOLVED");
        g.setResolution(resolution);
        g.setResolvedAt(LocalDateTime.now().format(DTF));
        g.setUpdatedAt(LocalDateTime.now().format(DTF));

        auditService.log("GRIEVANCE", grievanceId, "RESOLVED", "DPO", "DPO", null);
        return grievanceRepo.save(g);
    }

    public List<Grievance> getGrievancesByPrincipal(Long principalId) {
        return grievanceRepo.findByPrincipalId(principalId);
    }

    public List<Grievance> getAllGrievances() {
        return grievanceRepo.findAll();
    }

    public List<Grievance> getByStatus(String status) {
        return grievanceRepo.findByStatus(status);
    }

    private Grievance escalateGrievance(String grievanceId, String level, String reason) {
        Grievance g = grievanceRepo.findByGrievanceId(grievanceId)
                .orElseThrow(() -> new RuntimeException("Grievance not found: " + grievanceId));
        g.setStatus(level);
        g.setEscalationReason(reason);
        g.setUpdatedAt(LocalDateTime.now().format(DTF));
        auditService.log("GRIEVANCE", grievanceId, level, "SYSTEM", "SYSTEM",
                String.format("{\"reason\":\"%s\"}", reason));
        return grievanceRepo.save(g);
    }

    /**
     * AI-based grievance classification
     * Uses keyword matching + rule-based scoring (offline compatible)
     */
    private Map<String, Object> classifyGrievance(String description) {
        String lower = description.toLowerCase();
        String classification;
        double confidence;
        String priority;

        if (lower.contains("breach") || lower.contains("leak") || lower.contains("hack")) {
            classification = "DATA_BREACH";
            confidence = 0.92;
            priority = "CRITICAL";
        } else if (lower.contains("consent") && (lower.contains("without") || lower.contains("forced") || lower.contains("dark"))) {
            classification = "CONSENT_VIOLATION";
            confidence = 0.88;
            priority = "HIGH";
        } else if (lower.contains("unauthorized") || lower.contains("misuse")) {
            classification = "UNAUTHORIZED_PROCESSING";
            confidence = 0.85;
            priority = "HIGH";
        } else if (lower.contains("deny") || lower.contains("denied") || lower.contains("refused")) {
            classification = "DENIAL_OF_RIGHTS";
            confidence = 0.82;
            priority = "MEDIUM";
        } else if (lower.contains("dark pattern") || lower.contains("misleading")) {
            classification = "DARK_PATTERN";
            confidence = 0.80;
            priority = "HIGH";
        } else {
            classification = "OTHER";
            confidence = 0.60;
            priority = "MEDIUM";
        }

        return Map.of("classification", classification, "confidence", confidence, "priority", priority);
    }

    /** Dashboard statistics */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalRightsRequests", rightsRepo.count());
        stats.put("pendingRightsRequests", rightsRepo.findByStatus("SUBMITTED").size());
        stats.put("totalGrievances", grievanceRepo.count());
        stats.put("openGrievances", grievanceRepo.findByStatus("OPEN").size());
        stats.put("escalatedToDpo", grievanceRepo.findByStatus("ESCALATED_DPO").size());
        stats.put("escalatedToRegulator", grievanceRepo.findByStatus("ESCALATED_REGULATOR").size());
        return stats;
    }
}
