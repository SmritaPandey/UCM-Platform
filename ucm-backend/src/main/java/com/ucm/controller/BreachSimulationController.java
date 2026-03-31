package com.ucm.controller;

import com.ucm.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/simulation")
@CrossOrigin(origins = "*")
public class BreachSimulationController {

    private final BreachSimulationService simService;
    private final GapAnalysisService gapService;
    private final PurposeValidationEngine purposeEngine;
    private final DataIngestionService ingestionService;
    private final AIRiskEngine aiRiskEngine;
    private final ABACService abacService;
    private final CryptoBindingService cryptoService;

    public BreachSimulationController(BreachSimulationService simService, GapAnalysisService gapService,
            PurposeValidationEngine purposeEngine, DataIngestionService ingestionService,
            AIRiskEngine aiRiskEngine, ABACService abacService, CryptoBindingService cryptoService) {
        this.simService = simService;
        this.gapService = gapService;
        this.purposeEngine = purposeEngine;
        this.ingestionService = ingestionService;
        this.aiRiskEngine = aiRiskEngine;
        this.abacService = abacService;
        this.cryptoService = cryptoService;
    }

    // Breach Simulation
    @GetMapping("/scenarios")
    public ResponseEntity<?> scenarios() { return ResponseEntity.ok(simService.getScenarios()); }

    @PostMapping("/run")
    public ResponseEntity<?> run(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(simService.runSimulation(body.getOrDefault("scenario", "DATA_EXFILTRATION"), body.getOrDefault("executedBy", "admin")));
    }

    @GetMapping("/results")
    public ResponseEntity<?> results() { return ResponseEntity.ok(simService.getDashboard()); }

    @PostMapping("/audit-rehearsal")
    public ResponseEntity<?> auditRehearsal() { return ResponseEntity.ok(simService.runAuditRehearssal()); }

    // Gap Analysis
    @PostMapping("/gap-analysis")
    public ResponseEntity<?> gapAnalysis(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(gapService.runGapAnalysis(body.getOrDefault("sector", "BFSI")));
    }

    @GetMapping("/gap-reports")
    public ResponseEntity<?> gapReports() { return ResponseEntity.ok(gapService.getReports()); }

    @GetMapping("/iso-controls")
    public ResponseEntity<?> isoControls() { return ResponseEntity.ok(gapService.getISOControls()); }

    // Purpose Validation
    @PostMapping("/purpose-validate")
    public ResponseEntity<?> purposeValidate(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(purposeEngine.validatePurpose(body.get("consentId"), body.get("purpose"), body.get("category")));
    }

    @PostMapping("/purpose-audit")
    public ResponseEntity<?> purposeAudit() { return ResponseEntity.ok(purposeEngine.runPurposeAudit()); }

    @PostMapping("/dark-pattern-scan")
    public ResponseEntity<?> darkPatternScan(@RequestBody Map<String, Object> formMetadata) {
        return ResponseEntity.ok(purposeEngine.detectDarkPatterns(formMetadata));
    }

    // Data Ingestion
    @GetMapping("/ingestion/adapters")
    public ResponseEntity<?> adapters() { return ResponseEntity.ok(ingestionService.getAdapterTemplates()); }

    @GetMapping("/ingestion/dashboard")
    public ResponseEntity<?> ingestionDashboard() { return ResponseEntity.ok(ingestionService.getDashboard()); }

    @PostMapping("/ingestion/pipeline")
    public ResponseEntity<?> createPipeline(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(ingestionService.createPipeline((String) body.get("adapterCode"), body));
    }

    // AI Risk Engine
    @GetMapping("/ai-risk")
    public ResponseEntity<?> aiRisk() { return ResponseEntity.ok(aiRiskEngine.getDashboard()); }

    @PostMapping("/ai-risk/assess")
    public ResponseEntity<?> aiRiskAssess() { return ResponseEntity.ok(aiRiskEngine.calculateOrgRiskScore()); }

    @PostMapping("/ai-risk/anomalies")
    public ResponseEntity<?> anomalies() { return ResponseEntity.ok(aiRiskEngine.detectAnomalies()); }

    // ABAC
    @GetMapping("/abac")
    public ResponseEntity<?> abac() { return ResponseEntity.ok(abacService.getDashboard()); }

    @PostMapping("/abac/evaluate")
    public ResponseEntity<?> abacEval(@RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(abacService.evaluate(request));
    }

    // Crypto Binding
    @GetMapping("/crypto/chain")
    public ResponseEntity<?> chain() { return ResponseEntity.ok(cryptoService.getChainSummary()); }

    @PostMapping("/crypto/bind")
    public ResponseEntity<?> bind(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(cryptoService.bindArtifact(body.get("consentId"), body.getOrDefault("data", "")));
    }

    @GetMapping("/crypto/verify")
    public ResponseEntity<?> verifyChain() { return ResponseEntity.ok(cryptoService.verifyChainIntegrity()); }
}
