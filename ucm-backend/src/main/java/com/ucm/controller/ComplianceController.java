package com.ucm.controller;

import com.ucm.model.ComplianceMapping;
import com.ucm.service.ComplianceMappingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/compliance")
@CrossOrigin(origins = "*")
public class ComplianceController {

    private final ComplianceMappingService complianceService;

    public ComplianceController(ComplianceMappingService complianceService) {
        this.complianceService = complianceService;
    }

    @GetMapping("/mapping")
    public ResponseEntity<List<ComplianceMapping>> getAllMappings() {
        return ResponseEntity.ok(complianceService.getAllMappings());
    }

    @GetMapping("/mapping/module/{module}")
    public ResponseEntity<List<ComplianceMapping>> getByModule(@PathVariable String module) {
        return ResponseEntity.ok(complianceService.getByModule(module));
    }

    @GetMapping("/mapping/action/{action}")
    public ResponseEntity<Map<String, Object>> getLegalBasis(@PathVariable String action) {
        return ResponseEntity.ok(complianceService.getLegalBasisForConsent(action));
    }

    @GetMapping("/validate/{action}")
    public ResponseEntity<Map<String, Object>> validateAction(@PathVariable String action) {
        boolean compliant = complianceService.isActionCompliant(action);
        return ResponseEntity.ok(Map.of(
            "action", action,
            "compliant", compliant,
            "message", compliant ? "Action has valid legal mapping" : "WARNING: No legal mapping found for action"
        ));
    }
}
