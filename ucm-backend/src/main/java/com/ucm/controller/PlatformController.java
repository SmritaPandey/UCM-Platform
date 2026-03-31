package com.ucm.controller;

import com.ucm.service.AuditService;
import com.ucm.service.LanguageService;
import com.ucm.model.AuditLog;
import com.ucm.model.Language;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class PlatformController {

    private final AuditService auditService;
    private final LanguageService languageService;

    public PlatformController(AuditService auditService, LanguageService languageService) {
        this.auditService = auditService;
        this.languageService = languageService;
    }

    // --- Audit ---

    @GetMapping("/audit")
    public ResponseEntity<List<AuditLog>> getAuditLog() {
        return ResponseEntity.ok(auditService.getAll());
    }

    @GetMapping("/audit/{entityType}/{entityId}")
    public ResponseEntity<List<AuditLog>> getAuditByEntity(
            @PathVariable String entityType, @PathVariable String entityId) {
        return ResponseEntity.ok(auditService.getByEntity(entityType, entityId));
    }

    @GetMapping("/audit/validate")
    public ResponseEntity<Map<String, Object>> validateAuditChain() {
        boolean valid = auditService.validateChain();
        return ResponseEntity.ok(Map.of(
                "chainValid", valid,
                "message", valid ? "Audit chain integrity verified — no tampering detected"
                        : "WARNING: Audit chain integrity compromised — tampering detected!"
        ));
    }

    // --- Languages ---

    @GetMapping("/languages")
    public ResponseEntity<List<Language>> getLanguages() {
        return ResponseEntity.ok(languageService.getAllActiveLanguages());
    }

    @GetMapping("/languages/{code}")
    public ResponseEntity<Language> getLanguage(@PathVariable String code) {
        return languageService.getByCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/languages/detect")
    public ResponseEntity<Map<String, Object>> detectLanguage(@RequestBody Map<String, String> body) {
        String text = body.getOrDefault("text", "");
        return ResponseEntity.ok(languageService.detectLanguage(text));
    }

    @PostMapping("/languages/translate")
    public ResponseEntity<Map<String, Object>> translate(@RequestBody Map<String, String> body) {
        String text = body.getOrDefault("text", "");
        String source = body.getOrDefault("source", "en");
        String target = body.getOrDefault("target", "hi");
        String translated = languageService.translate(text, source, target);
        return ResponseEntity.ok(Map.of("original", text, "translated", translated,
                "source", source, "target", target));
    }

    // --- Health ---

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "platform", "UCM — Universal Consent & Compliance Management",
                "version", "1.0.0",
                "dpdpCompliant", true
        ));
    }
}
