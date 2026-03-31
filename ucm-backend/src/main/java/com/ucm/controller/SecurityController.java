package com.ucm.controller;

import com.ucm.service.QuantumSafeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/v1/security")
public class SecurityController {

    private final QuantumSafeService service;
    public SecurityController(QuantumSafeService service) { this.service = service; }

    @PostMapping("/keys/generate")
    public ResponseEntity<?> generate(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(service.generateKeyPair(
            req.getOrDefault("keyType", "SIGNING"), req.getOrDefault("algorithm", "CRYSTALS-Dilithium"),
            req.getOrDefault("purpose", "consent-signing"), req.getOrDefault("owner", "system")));
    }

    @PostMapping("/keys/{keyId}/rotate")
    public ResponseEntity<?> rotate(@PathVariable String keyId) { return ResponseEntity.ok(service.rotateKey(keyId)); }

    @DeleteMapping("/keys/{keyId}")
    public ResponseEntity<?> revoke(@PathVariable String keyId) { service.revokeKey(keyId); return ResponseEntity.ok(Map.of("status", "revoked")); }

    @PostMapping("/sign")
    public ResponseEntity<?> sign(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(service.signData(req.get("keyId"), req.get("data")));
    }

    @GetMapping("/keys")
    public ResponseEntity<?> getKeys() { return ResponseEntity.ok(service.getAllKeys()); }

    @GetMapping("/keys/active")
    public ResponseEntity<?> getActive() { return ResponseEntity.ok(service.getActiveKeys()); }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() { return ResponseEntity.ok(service.getStats()); }
}
