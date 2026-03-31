package com.ucm.controller;

import com.ucm.service.ConsentCreditScoreService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/v1/credit-score")
public class CreditScoreController {

    private final ConsentCreditScoreService service;
    public CreditScoreController(ConsentCreditScoreService service) { this.service = service; }

    @PostMapping("/calculate")
    public ResponseEntity<?> calculate(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(service.calculateScore(
            Long.valueOf(req.get("fiduciaryId").toString()),
            (String) req.get("organizationName"),
            (String) req.get("sectorCode"),
            Double.parseDouble(req.getOrDefault("consentCoverage", 80).toString()),
            Double.parseDouble(req.getOrDefault("misusePenalty", 5).toString()),
            Double.parseDouble(req.getOrDefault("breachPenalty", 10).toString()),
            Double.parseDouble(req.getOrDefault("grievanceScore", 20).toString()),
            Double.parseDouble(req.getOrDefault("vendorRiskScore", 15).toString()),
            Double.parseDouble(req.getOrDefault("retentionScore", 85).toString())
        ));
    }

    @GetMapping
    public ResponseEntity<?> getAll() { return ResponseEntity.ok(service.getAll()); }

    @GetMapping("/{scoreId}")
    public ResponseEntity<?> getById(@PathVariable String scoreId) {
        return service.getByScoreId(scoreId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/fiduciary/{id}")
    public ResponseEntity<?> getByFiduciary(@PathVariable Long id) { return ResponseEntity.ok(service.getByFiduciary(id)); }

    @GetMapping("/sector/{code}")
    public ResponseEntity<?> getBySector(@PathVariable String code) { return ResponseEntity.ok(service.getBySector(code)); }

    @GetMapping("/risk/{level}")
    public ResponseEntity<?> getByRisk(@PathVariable String level) { return ResponseEntity.ok(service.getByRiskLevel(level)); }

    @GetMapping("/history/{scoreId}")
    public ResponseEntity<?> getHistory(@PathVariable String scoreId) { return ResponseEntity.ok(service.getHistory(scoreId)); }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() { return ResponseEntity.ok(service.getStats()); }
}
