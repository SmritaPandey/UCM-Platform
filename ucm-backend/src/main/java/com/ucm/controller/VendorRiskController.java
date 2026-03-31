package com.ucm.controller;

import com.ucm.service.VendorRiskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/vendor-risk")
@CrossOrigin(origins = "*")
public class VendorRiskController {

    private final VendorRiskService service;
    public VendorRiskController(VendorRiskService service) { this.service = service; }

    @GetMapping
    public ResponseEntity<?> dashboard() { return ResponseEntity.ok(service.getDashboard()); }

    @GetMapping("/vendors")
    public ResponseEntity<?> allVendors() { return ResponseEntity.ok(service.getAllVendors()); }

    @GetMapping("/vendors/{vendorId}")
    public ResponseEntity<?> getVendor(@PathVariable String vendorId) {
        return service.getVendor(vendorId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/vendors")
    public ResponseEntity<?> register(@RequestBody Map<String, Object> data) { return ResponseEntity.ok(service.registerVendor(data)); }

    @PostMapping("/vendors/{vendorId}/assess")
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> assess(@PathVariable String vendorId, @RequestBody Map<String, Object> body) {
        Map<String, Integer> scores = (Map<String, Integer>) body.getOrDefault("scores", Map.of());
        return ResponseEntity.ok(service.assessVendor(vendorId, scores));
    }
}
