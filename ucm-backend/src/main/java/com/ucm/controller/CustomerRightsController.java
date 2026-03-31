package com.ucm.controller;

import com.ucm.service.CustomerRightsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/rights")
@CrossOrigin(origins = "*")
public class CustomerRightsController {

    private final CustomerRightsService service;
    public CustomerRightsController(CustomerRightsService service) { this.service = service; }

    @GetMapping
    public ResponseEntity<?> dashboard() { return ResponseEntity.ok(service.getDashboard()); }

    @GetMapping("/types")
    public ResponseEntity<?> types() { return ResponseEntity.ok(service.getRightTypes()); }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(service.createRequest(
            (String) body.getOrDefault("rightType", "ACCESS"),
            Long.parseLong(body.getOrDefault("principalId", "0").toString()),
            (String) body.getOrDefault("description", ""),
            (String) body.getOrDefault("sector", "BFSI")));
    }

    @PostMapping("/{requestId}/advance")
    public ResponseEntity<?> advance(@PathVariable String requestId, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.advanceState(requestId,
            body.getOrDefault("actor", "system"), body.get("notes")));
    }
}
