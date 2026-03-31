package com.ucm.controller;

import com.ucm.service.IncidentResponseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/incidents")
@CrossOrigin(origins = "*")
public class IncidentResponseController {

    private final IncidentResponseService service;
    public IncidentResponseController(IncidentResponseService service) { this.service = service; }

    @GetMapping
    public ResponseEntity<?> dashboard() { return ResponseEntity.ok(service.getDashboard()); }

    @GetMapping("/{incidentId}")
    public ResponseEntity<?> get(@PathVariable String incidentId) {
        return service.getIncident(incidentId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.createIncident(
            body.getOrDefault("type", "API_ABUSE"), body.getOrDefault("description", ""),
            body.getOrDefault("affectedSystem", "UNKNOWN"),
            Integer.parseInt(body.getOrDefault("affectedRecords", "0")),
            body.getOrDefault("detectionSource", "MANUAL")));
    }

    @PostMapping("/{incidentId}/advance")
    public ResponseEntity<?> advance(@PathVariable String incidentId, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.advanceState(incidentId, body.getOrDefault("actor", "system"), body.get("notes")));
    }

    @PostMapping("/{incidentId}/cert-in")
    public ResponseEntity<?> certIn(@PathVariable String incidentId) {
        return ResponseEntity.ok(service.generateCertInNotification(incidentId));
    }

    @PostMapping("/{incidentId}/dpdp-board")
    public ResponseEntity<?> dpdpBoard(@PathVariable String incidentId) {
        return ResponseEntity.ok(service.generateDPDPBoardNotification(incidentId));
    }

    @PostMapping("/{incidentId}/rca")
    public ResponseEntity<?> rca(@PathVariable String incidentId, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.generateRCA(incidentId, body.getOrDefault("analyst", "system")));
    }
}
