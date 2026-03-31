package com.ucm.controller;

import com.ucm.model.DataUsageLog;
import com.ucm.model.LineageRecord;
import com.ucm.model.CrossBorderTransfer;
import com.ucm.model.ChildDataProtection;
import com.ucm.model.ObligationTracker;
import com.ucm.model.EvidenceRecord;
import com.ucm.service.DataLineageService;
import com.ucm.service.ProtectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class DataGovernanceController {

    private final DataLineageService lineageService;
    private final ProtectionService protectionService;

    public DataGovernanceController(DataLineageService lineageService, ProtectionService protectionService) {
        this.lineageService = lineageService;
        this.protectionService = protectionService;
    }

    // --- Real-Time Consent Validation (Zero-Trust) ---

    @PostMapping("/consent/validate")
    public ResponseEntity<Map<String, Object>> validateConsent(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(lineageService.validateConsentForAccess(
            body.get("consentId"), body.get("purposeCode"), body.get("dataCategory")
        ));
    }

    // --- Data Usage Tracking ---

    @GetMapping("/data-usage/consent/{consentId}")
    public ResponseEntity<List<DataUsageLog>> getUsageByConsent(@PathVariable String consentId) {
        return ResponseEntity.ok(lineageService.getUsageByConsent(consentId));
    }

    @GetMapping("/data-usage/principal/{principalId}")
    public ResponseEntity<List<DataUsageLog>> getUsageByPrincipal(@PathVariable Long principalId) {
        return ResponseEntity.ok(lineageService.getUsageByPrincipal(principalId));
    }

    @GetMapping("/data-usage/flagged")
    public ResponseEntity<List<DataUsageLog>> getFlaggedUsage() {
        return ResponseEntity.ok(lineageService.getFlaggedUsage());
    }

    // --- Data Lineage ---

    @PostMapping("/lineage")
    public ResponseEntity<LineageRecord> addLineageStep(@RequestBody LineageRecord record) {
        return ResponseEntity.ok(lineageService.addLineageStep(record));
    }

    @GetMapping("/lineage/principal/{principalId}")
    public ResponseEntity<Map<String, Object>> getLineageGraph(@PathVariable Long principalId) {
        return ResponseEntity.ok(lineageService.getLineageGraph(principalId));
    }

    // --- Cross-Border Transfers ---

    @PostMapping("/cross-border")
    public ResponseEntity<CrossBorderTransfer> initiateTransfer(@RequestBody CrossBorderTransfer transfer) {
        return ResponseEntity.ok(lineageService.initiateTransfer(transfer));
    }

    @GetMapping("/cross-border/fiduciary/{fiduciaryId}")
    public ResponseEntity<List<CrossBorderTransfer>> getTransfersByFiduciary(@PathVariable Long fiduciaryId) {
        return ResponseEntity.ok(lineageService.getTransfersByFiduciary(fiduciaryId));
    }

    @GetMapping("/cross-border/flagged")
    public ResponseEntity<List<CrossBorderTransfer>> getFlaggedTransfers() {
        return ResponseEntity.ok(lineageService.getFlaggedTransfers());
    }

    // --- Child Data Protection ---

    @PostMapping("/child-protection")
    public ResponseEntity<ChildDataProtection> registerChildProtection(@RequestBody ChildDataProtection protection) {
        return ResponseEntity.ok(protectionService.registerChildProtection(protection));
    }

    @PostMapping("/child-protection/validate")
    public ResponseEntity<Map<String, Object>> validateChildProcessing(@RequestBody Map<String, Object> body) {
        Long principalId = Long.valueOf(body.get("principalId").toString());
        String dataCategory = body.getOrDefault("dataCategory", "").toString();
        return ResponseEntity.ok(protectionService.validateChildProcessing(principalId, dataCategory));
    }

    // --- Obligation Tracking ---

    @PostMapping("/obligations")
    public ResponseEntity<ObligationTracker> createTracker(@RequestBody ObligationTracker tracker) {
        return ResponseEntity.ok(protectionService.createTracker(tracker));
    }

    @GetMapping("/obligations/fiduciary/{fiduciaryId}")
    public ResponseEntity<List<ObligationTracker>> getByFiduciary(@PathVariable Long fiduciaryId) {
        return ResponseEntity.ok(protectionService.getByFiduciary(fiduciaryId));
    }

    @GetMapping("/obligations/fiduciary/{fiduciaryId}/score")
    public ResponseEntity<Map<String, Object>> getComplianceScore(@PathVariable Long fiduciaryId) {
        return ResponseEntity.ok(protectionService.getFiduciaryComplianceScore(fiduciaryId));
    }

    @GetMapping("/obligations/non-compliant")
    public ResponseEntity<List<ObligationTracker>> getNonCompliant() {
        return ResponseEntity.ok(protectionService.getNonCompliant());
    }

    @PostMapping("/obligations/{trackerId}/assess")
    public ResponseEntity<ObligationTracker> assessObligation(
            @PathVariable String trackerId, @RequestBody Map<String, Object> body) {
        int score = Integer.parseInt(body.get("score").toString());
        String details = body.getOrDefault("details", "").toString();
        return ResponseEntity.ok(protectionService.assessObligation(trackerId, score, details));
    }

    // --- Evidence Vault ---

    @PostMapping("/evidence")
    public ResponseEntity<EvidenceRecord> storeEvidence(@RequestBody EvidenceRecord evidence) {
        return ResponseEntity.ok(protectionService.storeEvidence(evidence));
    }

    @GetMapping("/evidence/{entityType}/{entityId}")
    public ResponseEntity<List<EvidenceRecord>> getEvidence(@PathVariable String entityType, @PathVariable String entityId) {
        return ResponseEntity.ok(protectionService.getEvidenceForEntity(entityType, entityId));
    }

    // --- Stats ---

    @GetMapping("/data-governance/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(lineageService.getStats());
    }
}
