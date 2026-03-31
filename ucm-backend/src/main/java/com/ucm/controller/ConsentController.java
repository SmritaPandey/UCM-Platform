package com.ucm.controller;

import com.ucm.model.ConsentRecord;
import com.ucm.service.ConsentService;
import com.ucm.service.ConsentArtifactService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/consent")
@CrossOrigin(origins = "*")
public class ConsentController {

    private final ConsentService consentService;
    private final ConsentArtifactService artifactService;

    public ConsentController(ConsentService consentService, ConsentArtifactService artifactService) {
        this.consentService = consentService;
        this.artifactService = artifactService;
    }

    @PostMapping
    public ResponseEntity<ConsentRecord> createConsent(@RequestBody ConsentRecord record) {
        return ResponseEntity.ok(consentService.createConsent(record));
    }

    @GetMapping
    public ResponseEntity<List<ConsentRecord>> getAllConsents() {
        return ResponseEntity.ok(consentService.getAllConsents());
    }

    @GetMapping("/{consentId}")
    public ResponseEntity<ConsentRecord> getConsent(@PathVariable String consentId) {
        return consentService.getByConsentId(consentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{consentId}")
    public ResponseEntity<ConsentRecord> updateConsent(
            @PathVariable String consentId,
            @RequestBody ConsentRecord updates) {
        return ResponseEntity.ok(consentService.updateConsent(consentId, updates));
    }

    @DeleteMapping("/{consentId}")
    public ResponseEntity<Void> deleteConsent(@PathVariable String consentId) {
        consentService.deleteConsent(consentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{consentId}/present-notice")

    public ResponseEntity<ConsentRecord> presentNotice(@PathVariable String consentId) {
        return ResponseEntity.ok(consentService.presentNotice(consentId));
    }

    @PostMapping("/{consentId}/grant")
    public ResponseEntity<ConsentRecord> grantConsent(@PathVariable String consentId) {
        return ResponseEntity.ok(consentService.grantConsent(consentId));
    }

    @PostMapping("/{consentId}/partial-grant")
    public ResponseEntity<ConsentRecord> partialGrant(@PathVariable String consentId) {
        return ResponseEntity.ok(consentService.partialGrant(consentId));
    }

    @PostMapping("/{consentId}/deny")
    public ResponseEntity<ConsentRecord> denyConsent(@PathVariable String consentId) {
        return ResponseEntity.ok(consentService.denyConsent(consentId));
    }

    @PostMapping("/{consentId}/revoke")
    public ResponseEntity<ConsentRecord> revokeConsent(@PathVariable String consentId) {
        return ResponseEntity.ok(consentService.revokeConsent(consentId));
    }

    @PostMapping("/{consentId}/dispute")
    public ResponseEntity<ConsentRecord> dispute(@PathVariable String consentId) {
        return ResponseEntity.ok(consentService.dispute(consentId));
    }

    @GetMapping("/{consentId}/artifacts")
    public ResponseEntity<Object> getArtifacts(@PathVariable String consentId) {
        return ResponseEntity.ok(artifactService.getByConsentId(consentId));
    }

    @GetMapping("/principal/{principalId}")
    public ResponseEntity<List<ConsentRecord>> getByPrincipal(@PathVariable Long principalId) {
        return ResponseEntity.ok(consentService.getByPrincipal(principalId));
    }

    @GetMapping("/sector/{sectorId}")
    public ResponseEntity<List<ConsentRecord>> getBySector(@PathVariable Long sectorId) {
        return ResponseEntity.ok(consentService.getBySector(sectorId));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(consentService.getDashboardStats());
    }
}
