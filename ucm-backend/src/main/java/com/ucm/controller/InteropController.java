package com.ucm.controller;

import com.ucm.service.GlobalInteropService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/v1/interop")
public class InteropController {

    private final GlobalInteropService service;
    public InteropController(GlobalInteropService service) { this.service = service; }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(service.initiateTransfer(
            req.get("consentId"), req.get("sourceJurisdiction"), req.get("targetJurisdiction"), req.get("legalBasis")));
    }

    @GetMapping("/mappings")
    public ResponseEntity<?> getMappings() { return ResponseEntity.ok(service.getAllMappings()); }

    @GetMapping("/mappings/{source}/{target}")
    public ResponseEntity<?> getMappings(@PathVariable String source, @PathVariable String target) {
        return ResponseEntity.ok(service.getMappings(source, target));
    }

    @GetMapping("/transfers")
    public ResponseEntity<?> getTransfers() { return ResponseEntity.ok(service.getTransfers()); }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() { return ResponseEntity.ok(service.getStats()); }
}
