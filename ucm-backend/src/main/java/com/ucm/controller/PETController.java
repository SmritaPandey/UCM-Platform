package com.ucm.controller;

import com.ucm.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/v1/pet")
public class PETController {

    private final DifferentialPrivacyService dpService;
    private final FederatedLearningService flService;
    private final ZeroKnowledgeService zkService;

    public PETController(DifferentialPrivacyService dp, FederatedLearningService fl, ZeroKnowledgeService zk) {
        this.dpService = dp; this.flService = fl; this.zkService = zk;
    }

    @PostMapping("/dp/laplace")
    public ResponseEntity<?> applyLaplace(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(dpService.applyLaplaceNoise(
            Double.parseDouble(req.get("value").toString()),
            Double.parseDouble(req.getOrDefault("epsilon", 1.0).toString()),
            Double.parseDouble(req.getOrDefault("sensitivity", 1.0).toString())));
    }

    @PostMapping("/dp/gaussian")
    public ResponseEntity<?> applyGaussian(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(dpService.applyGaussianNoise(
            Double.parseDouble(req.get("value").toString()),
            Double.parseDouble(req.getOrDefault("epsilon", 1.0).toString()),
            Double.parseDouble(req.getOrDefault("delta", 1e-5).toString()),
            Double.parseDouble(req.getOrDefault("sensitivity", 1.0).toString())));
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/dp/anonymize")
    public ResponseEntity<?> anonymize(@RequestBody Map<String, Object> req) {
        List<Double> values = ((List<Number>) req.get("values")).stream().map(Number::doubleValue).toList();
        return ResponseEntity.ok(dpService.anonymizeDataset(values, Double.parseDouble(req.getOrDefault("epsilon", 1.0).toString())));
    }

    @PostMapping("/fl/round")
    public ResponseEntity<?> flRound(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(flService.executeRound(
            Integer.parseInt(req.getOrDefault("participants", 5).toString()),
            (String) req.getOrDefault("datasetId", "default"),
            (String) req.getOrDefault("purpose", "compliance")));
    }

    @PostMapping("/zkp/prove")
    public ResponseEntity<?> prove(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(zkService.createProof(req.get("consentId"), req.get("dataHash")));
    }

    @PostMapping("/zkp/verify")
    public ResponseEntity<?> verify(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(zkService.verifyProof(
            req.get("dataHash"), req.get("commitment"), req.get("challenge"), req.get("response"), req.get("nonce")));
    }

    @GetMapping("/operations")
    public ResponseEntity<?> getOperations() {
        Map<String, Object> ops = new LinkedHashMap<>();
        ops.put("differentialPrivacy", dpService.getOperations());
        ops.put("federatedLearning", flService.getRounds());
        ops.put("zeroKnowledgeProofs", zkService.getProofs());
        return ResponseEntity.ok(ops);
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() { return ResponseEntity.ok(dpService.getStats()); }
}
