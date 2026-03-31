package com.ucm.controller;

import com.ucm.service.DataRetentionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/retention")
@CrossOrigin(origins = "*")
public class DataRetentionController {

    private final DataRetentionService service;
    public DataRetentionController(DataRetentionService service) { this.service = service; }

    @GetMapping
    public ResponseEntity<?> dashboard() { return ResponseEntity.ok(service.getDashboard()); }

    @GetMapping("/policies")
    public ResponseEntity<?> policies() { return ResponseEntity.ok(service.getPolicies()); }

    @PostMapping("/scan")
    public ResponseEntity<?> scan() { return ResponseEntity.ok(service.runRetentionScan()); }

    @PostMapping("/erase")
    public ResponseEntity<?> erase(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.executeErasure(
            body.getOrDefault("consentId", ""), body.getOrDefault("category", ""),
            body.getOrDefault("executedBy", "system")));
    }
}
