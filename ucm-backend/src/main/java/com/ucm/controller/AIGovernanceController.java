package com.ucm.controller;

import com.ucm.model.AIModel;
import com.ucm.service.AIGovernanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/v1/ai-governance")
public class AIGovernanceController {

    private final AIGovernanceService service;
    public AIGovernanceController(AIGovernanceService service) { this.service = service; }

    @PostMapping("/models/register")
    public ResponseEntity<?> register(@RequestBody AIModel model) { return ResponseEntity.ok(service.registerModel(model)); }

    @PostMapping("/decisions/log")
    public ResponseEntity<?> logDecision(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(service.logDecision(
            (String) req.get("modelId"), (String) req.get("input"), (String) req.get("output"),
            Double.parseDouble(req.getOrDefault("confidence", 0.9).toString()),
            (String) req.get("explanation"), (String) req.getOrDefault("riskImpact", "LOW"),
            Integer.parseInt(req.getOrDefault("dataSubjects", 0).toString())));
    }

    @PostMapping("/bias/detect")
    public ResponseEntity<?> detectBias(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(service.detectBias(
            (String) req.get("modelId"), (String) req.get("biasType"), (String) req.get("affectedGroup"),
            Double.parseDouble(req.getOrDefault("disparityScore", 0.1).toString())));
    }

    @GetMapping("/decisions/{decisionId}/explain")
    public ResponseEntity<?> explain(@PathVariable String decisionId) { return ResponseEntity.ok(service.explainDecision(decisionId)); }

    @GetMapping("/models/{modelId}/audit")
    public ResponseEntity<?> audit(@PathVariable String modelId) { return ResponseEntity.ok(service.auditModel(modelId)); }

    @GetMapping("/models")
    public ResponseEntity<?> getModels() { return ResponseEntity.ok(service.getAllModels()); }

    @GetMapping("/decisions/{modelId}")
    public ResponseEntity<?> getDecisions(@PathVariable String modelId) { return ResponseEntity.ok(service.getDecisions(modelId)); }

    @GetMapping("/bias/{modelId}")
    public ResponseEntity<?> getBias(@PathVariable String modelId) { return ResponseEntity.ok(service.getBiasReports(modelId)); }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() { return ResponseEntity.ok(service.getStats()); }
}
