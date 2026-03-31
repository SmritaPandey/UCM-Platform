package com.ucm.controller;

import com.ucm.service.ConsentLedgerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/v1/ledger")
public class LedgerController {

    private final ConsentLedgerService ledgerService;
    public LedgerController(ConsentLedgerService ledgerService) { this.ledgerService = ledgerService; }

    @PostMapping("/add")
    public ResponseEntity<?> addConsent(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(ledgerService.addConsent(
            req.get("consentId"), req.get("principalId"), req.get("fiduciaryId"), req.get("action")));
    }

    @GetMapping("/verify/{consentId}")
    public ResponseEntity<?> verify(@PathVariable String consentId) {
        return ResponseEntity.ok(ledgerService.verifyConsent(consentId));
    }

    @GetMapping("/proof/{consentId}")
    public ResponseEntity<?> auditProof(@PathVariable String consentId) {
        return ResponseEntity.ok(ledgerService.generateAuditProof(consentId));
    }

    @GetMapping("/chain/verify")
    public ResponseEntity<?> verifyChain() { return ResponseEntity.ok(ledgerService.verifyChain()); }

    @GetMapping("/blocks")
    public ResponseEntity<?> getBlocks() { return ResponseEntity.ok(ledgerService.getAllBlocks()); }

    @PostMapping("/blocks/new")
    public ResponseEntity<?> createBlock() { return ResponseEntity.ok(ledgerService.createNewBlock()); }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() { return ResponseEntity.ok(ledgerService.getStats()); }
}
