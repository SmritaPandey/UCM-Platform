package com.ucm.controller;

import com.ucm.model.TrustFramework;
import com.ucm.service.ComplianceExchangeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/v1/ndce")
public class ExchangeController {

    private final ComplianceExchangeService service;
    public ExchangeController(ComplianceExchangeService service) { this.service = service; }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(service.verifyConsent(req.get("sourceOrgId"), req.get("targetOrgId"), req.get("consentId")));
    }

    @PostMapping("/share")
    public ResponseEntity<?> share(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(service.shareConsent(req.get("sourceOrgId"), req.get("targetOrgId"), req.get("consentId"), req.get("payload")));
    }

    @PostMapping("/revoke")
    public ResponseEntity<?> revoke(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(service.revokeConsent(req.get("consentId"), req.get("initiatorOrgId")));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody TrustFramework org) {
        return ResponseEntity.ok(service.registerOrganization(org));
    }

    @GetMapping("/organizations")
    public ResponseEntity<?> getOrgs() { return ResponseEntity.ok(service.getActiveOrganizations()); }

    @GetMapping("/transactions")
    public ResponseEntity<?> getTx() { return ResponseEntity.ok(service.getTransactions()); }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() { return ResponseEntity.ok(service.getStats()); }
}
