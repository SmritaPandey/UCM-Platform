package com.ucm.controller;

import com.ucm.model.ValidationAlert;
import com.ucm.validation.ConsentValidator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/validation")
@CrossOrigin(origins = "*")
public class ValidationController {

    private final ConsentValidator validator;

    public ValidationController(ConsentValidator validator) {
        this.validator = validator;
    }

    @PostMapping("/check")
    public ResponseEntity<Map<String, Object>> check(@RequestBody Map<String, String> request) {
        String usageLogId = request.get("usageLogId");
        return ResponseEntity.ok(validator.validateUsage(usageLogId));
    }

    @PostMapping("/scan-all")
    public ResponseEntity<Map<String, Object>> scanAll() {
        return ResponseEntity.ok(validator.scanAll());
    }

    @GetMapping("/alerts")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(validator.getDashboard());
    }

    @GetMapping("/alerts/open")
    public ResponseEntity<List<ValidationAlert>> openAlerts() {
        return ResponseEntity.ok(validator.getOpenAlerts());
    }

    @PostMapping("/alerts/{alertId}/resolve")
    public ResponseEntity<ValidationAlert> resolve(@PathVariable String alertId, @RequestBody Map<String, String> request) {
        ValidationAlert resolved = validator.resolveAlert(alertId, request.getOrDefault("resolvedBy", "system"));
        if (resolved == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(resolved);
    }
}
