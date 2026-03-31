package com.ucm.service;

import com.ucm.model.DataUsageLog;
import com.ucm.model.LineageRecord;
import com.ucm.model.CrossBorderTransfer;
import com.ucm.repository.DataUsageLogRepository;
import com.ucm.repository.LineageRecordRepository;
import com.ucm.repository.CrossBorderTransferRepository;
import com.ucm.repository.ConsentRecordRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Data Usage & Lineage Tracking Service
 * Tracks data flow: Source → Processing → Sharing → Storage
 * Classifies usage as VALID / OVERUSE / MISUSE / UNAUTHORIZED
 * Zero-trust: validates consent before every data access
 */
@Service
public class DataLineageService {

    private final DataUsageLogRepository usageRepo;
    private final LineageRecordRepository lineageRepo;
    private final CrossBorderTransferRepository crossBorderRepo;
    private final ConsentRecordRepository consentRepo;
    private final AuditService auditService;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    // Approved jurisdictions per DPDP Section 16
    private static final Set<String> APPROVED_JURISDICTIONS = Set.of(
        "IN", "GB", "EU", "SG", "JP", "AU", "CA"
    );

    public DataLineageService(DataUsageLogRepository usageRepo,
                               LineageRecordRepository lineageRepo,
                               CrossBorderTransferRepository crossBorderRepo,
                               ConsentRecordRepository consentRepo,
                               AuditService auditService) {
        this.usageRepo = usageRepo;
        this.lineageRepo = lineageRepo;
        this.crossBorderRepo = crossBorderRepo;
        this.consentRepo = consentRepo;
        this.auditService = auditService;
    }

    // ============== REAL-TIME CONSENT VALIDATION (ZERO-TRUST) ==============

    /**
     * Validate consent before data access. Called before EVERY data processing action.
     * Returns validation result with legal basis.
     */
    public Map<String, Object> validateConsentForAccess(String consentId, String purposeCode, String dataCategory) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("consentId", consentId);
        result.put("purposeCode", purposeCode);
        result.put("dataCategory", dataCategory);
        result.put("validatedAt", LocalDateTime.now().format(DTF));

        var consent = consentRepo.findByConsentId(consentId);
        if (consent.isEmpty()) {
            result.put("valid", false);
            result.put("reason", "Consent not found");
            result.put("action", "BLOCK");
            return result;
        }

        var record = consent.get();
        String status = record.getStatus().name();

        // Check if consent is active
        if (!"EXPLICIT_GRANTED".equals(status) && !"PARTIAL_GRANTED".equals(status)) {
            result.put("valid", false);
            result.put("reason", "Consent not in active state: " + status);
            result.put("action", "BLOCK");
            logUsage(consentId, dataCategory, purposeCode, "PROCESSING", "UNAUTHORIZED");
            return result;
        }

        // Check expiry
        if (record.getExpiresAt() != null) {
            LocalDateTime expiry = LocalDateTime.parse(record.getExpiresAt(), DTF);
            if (LocalDateTime.now().isAfter(expiry)) {
                result.put("valid", false);
                result.put("reason", "Consent expired at: " + record.getExpiresAt());
                result.put("action", "BLOCK");
                return result;
            }
        }

        result.put("valid", true);
        result.put("reason", "Consent active and valid");
        result.put("action", "ALLOW");
        result.put("legalBasis", "DPDP Section 6(1) — Valid consent");
        logUsage(consentId, dataCategory, purposeCode, "PROCESSING", "VALID");
        return result;
    }

    // ============== DATA USAGE LOGGING ==============

    public DataUsageLog logUsage(String consentId, String dataCategory, String purposeCode,
                                  String actionType, String classification) {
        DataUsageLog log = new DataUsageLog();
        log.setLogId("DUL-" + UUID.randomUUID().toString().substring(0, 8));
        log.setConsentId(consentId);
        log.setDataCategory(dataCategory);
        log.setPurposeCode(purposeCode);
        log.setActionType(actionType);
        log.setClassification(classification);
        log.setFlagged("MISUSE".equals(classification) || "UNAUTHORIZED".equals(classification) ? 1 : 0);
        log.setCreatedAt(LocalDateTime.now().format(DTF));
        return usageRepo.save(log);
    }

    public List<DataUsageLog> getUsageByConsent(String consentId) {
        return usageRepo.findByConsentId(consentId);
    }

    public List<DataUsageLog> getUsageByPrincipal(Long principalId) {
        return usageRepo.findByPrincipalId(principalId);
    }

    public List<DataUsageLog> getFlaggedUsage() {
        return usageRepo.findByFlagged(1);
    }

    public List<DataUsageLog> getByClassification(String classification) {
        return usageRepo.findByClassification(classification);
    }

    // ============== DATA LINEAGE ==============

    public LineageRecord addLineageStep(LineageRecord record) {
        record.setLineageId("LIN-" + UUID.randomUUID().toString().substring(0, 8));
        record.setTimestamp(LocalDateTime.now().format(DTF));
        return lineageRepo.save(record);
    }

    /** Get full lineage graph for a data principal */
    public Map<String, Object> getLineageGraph(Long principalId) {
        List<LineageRecord> records = lineageRepo.findByPrincipalIdOrderBySequenceNumber(principalId);

        Map<String, Object> graph = new LinkedHashMap<>();
        graph.put("principalId", principalId);
        graph.put("totalSteps", records.size());

        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, String>> edges = new ArrayList<>();

        for (LineageRecord r : records) {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("step", r.getSequenceNumber());
            node.put("source", r.getSourceSystem());
            node.put("processing", r.getProcessingStep());
            node.put("destination", r.getDestinationSystem());
            node.put("dataCategory", r.getDataCategory());
            node.put("consentId", r.getConsentId());
            node.put("timestamp", r.getTimestamp());
            nodes.add(node);

            if (r.getDestinationSystem() != null) {
                edges.add(Map.of(
                    "from", r.getSourceSystem(),
                    "to", r.getDestinationSystem(),
                    "label", r.getProcessingStep()
                ));
            }
        }

        graph.put("nodes", nodes);
        graph.put("edges", edges);
        return graph;
    }

    // ============== CROSS-BORDER GOVERNANCE ==============

    public CrossBorderTransfer initiateTransfer(CrossBorderTransfer transfer) {
        transfer.setTransferId("CBT-" + UUID.randomUUID().toString().substring(0, 8));
        transfer.setCreatedAt(LocalDateTime.now().format(DTF));
        transfer.setUpdatedAt(transfer.getCreatedAt());

        // Risk scoring
        int riskScore = calculateCrossBorderRisk(transfer);
        transfer.setRiskScore(riskScore);

        // Check jurisdiction approval
        boolean approved = APPROVED_JURISDICTIONS.contains(transfer.getDestinationCountry());
        transfer.setApprovedJurisdiction(approved ? 1 : 0);

        if (!approved) {
            transfer.setStatus("FLAGGED");
        } else if (riskScore > 70) {
            transfer.setStatus("PENDING");
        } else {
            transfer.setStatus("APPROVED");
        }

        CrossBorderTransfer saved = crossBorderRepo.save(transfer);
        auditService.log("CROSS_BORDER", saved.getTransferId(), "INITIATED",
                "FIDUCIARY", String.valueOf(transfer.getFiduciaryId()),
                String.format("{\"destination\":\"%s\",\"risk\":%d,\"approved\":%b}",
                        transfer.getDestinationCountry(), riskScore, approved));
        return saved;
    }

    public List<CrossBorderTransfer> getTransfersByFiduciary(Long fiduciaryId) {
        return crossBorderRepo.findByFiduciaryId(fiduciaryId);
    }

    public List<CrossBorderTransfer> getFlaggedTransfers() {
        return crossBorderRepo.findByStatus("FLAGGED");
    }

    private int calculateCrossBorderRisk(CrossBorderTransfer transfer) {
        int risk = 30; // Base risk
        if (!APPROVED_JURISDICTIONS.contains(transfer.getDestinationCountry())) risk += 40;

        String categories = transfer.getDataCategories().toLowerCase();
        if (categories.contains("health") || categories.contains("financial")) risk += 20;
        if (categories.contains("biometric") || categories.contains("genetic")) risk += 25;
        if (categories.contains("children") || categories.contains("minor")) risk += 30;

        return Math.min(risk, 100);
    }

    /** Dashboard stats */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsageLogs", usageRepo.count());
        stats.put("flaggedUsages", usageRepo.findByFlagged(1).size());
        stats.put("misuseDetected", usageRepo.findByClassification("MISUSE").size());
        stats.put("unauthorizedAccess", usageRepo.findByClassification("UNAUTHORIZED").size());
        stats.put("totalLineageRecords", lineageRepo.count());
        stats.put("totalCrossBorderTransfers", crossBorderRepo.count());
        stats.put("flaggedTransfers", crossBorderRepo.findByStatus("FLAGGED").size());
        return stats;
    }
}
