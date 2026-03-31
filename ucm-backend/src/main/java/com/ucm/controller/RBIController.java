package com.ucm.controller;

import com.ucm.service.RBIComplianceService;
import com.ucm.service.ControlEngine;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/rbi")
@CrossOrigin(origins = "*")
public class RBIController {

    private final RBIComplianceService rbiService;
    private final ControlEngine controlEngine;

    public RBIController(RBIComplianceService rbiService, ControlEngine controlEngine) {
        this.rbiService = rbiService;
        this.controlEngine = controlEngine;
    }

    @GetMapping("/domains")
    public ResponseEntity<?> getDomains() {
        return ResponseEntity.ok(rbiService.getDomains());
    }

    @GetMapping("/raci")
    public ResponseEntity<List<Map<String, Object>>> getRACIMatrix() {
        return ResponseEntity.ok(rbiService.getRACIMatrix());
    }

    @GetMapping("/score")
    public ResponseEntity<Map<String, Object>> getScore() {
        return ResponseEntity.ok(rbiService.getOverallScore());
    }

    @PostMapping("/assess")
    public ResponseEntity<Map<String, Object>> assess() {
        return ResponseEntity.ok(rbiService.runAssessment());
    }

    // GRC Control Engine endpoints
    @GetMapping("/controls")
    public ResponseEntity<Map<String, Object>> getControls() {
        return ResponseEntity.ok(controlEngine.getRiskSummary());
    }

    @GetMapping("/controls/category/{category}")
    public ResponseEntity<List<Map<String, Object>>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(controlEngine.getByCategory(category));
    }

    @GetMapping("/controls/risk-matrix")
    public ResponseEntity<List<Map<String, Object>>> getRiskMatrix() {
        return ResponseEntity.ok(controlEngine.getRiskMatrix());
    }
}
