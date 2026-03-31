package com.ucm.controller;

import com.ucm.pii.PIIScanner;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/pii")
@CrossOrigin(origins = "*")
public class PIIController {

    private final PIIScanner piiScanner;

    public PIIController(PIIScanner piiScanner) {
        this.piiScanner = piiScanner;
    }

    @PostMapping("/scan")
    public ResponseEntity<Map<String, Object>> scan(@RequestBody Map<String, String> request) {
        String source = request.getOrDefault("source", "manual-input");
        String field = request.getOrDefault("field", "text");
        String text = request.getOrDefault("text", "");
        return ResponseEntity.ok(piiScanner.scanText(source, field, text));
    }

    @PostMapping("/scan-full")
    public ResponseEntity<Map<String, Object>> fullScan() {
        return ResponseEntity.ok(piiScanner.runFullScan());
    }

    @GetMapping("/results")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(piiScanner.getDashboard());
    }

    @GetMapping("/results/{scanId}")
    public ResponseEntity<?> getResults(@PathVariable String scanId) {
        return ResponseEntity.ok(piiScanner.getResults(scanId));
    }

    @GetMapping("/type/{piiType}")
    public ResponseEntity<?> getByType(@PathVariable String piiType) {
        return ResponseEntity.ok(piiScanner.getByType(piiType));
    }
}
