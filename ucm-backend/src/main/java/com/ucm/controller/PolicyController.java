package com.ucm.controller;

import com.ucm.model.Policy;
import com.ucm.service.PolicyEngineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/policies")
@CrossOrigin(origins = "*")
public class PolicyController {

    private final PolicyEngineService service;

    public PolicyController(PolicyEngineService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Policy>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{policyId}")
    public ResponseEntity<Policy> getByPolicyId(@PathVariable String policyId) {
        return service.getByPolicyId(policyId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/sector/{sectorCode}")
    public ResponseEntity<List<Policy>> getBySector(@PathVariable String sectorCode) {
        return ResponseEntity.ok(service.getBySector(sectorCode));
    }

    @GetMapping("/applicable/{sectorCode}")
    public ResponseEntity<List<Policy>> getApplicable(@PathVariable String sectorCode) {
        return ResponseEntity.ok(service.getApplicablePolicies(sectorCode));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Policy>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(service.getByStatus(status));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Policy>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(service.getByCategory(category));
    }

    @PostMapping
    public ResponseEntity<Policy> create(@RequestBody Policy policy) {
        return ResponseEntity.ok(service.create(policy));
    }

    @PutMapping("/{policyId}")
    public ResponseEntity<Policy> update(@PathVariable String policyId, @RequestBody Policy updates) {
        return ResponseEntity.ok(service.update(policyId, updates));
    }

    @DeleteMapping("/{policyId}")
    public ResponseEntity<Void> delete(@PathVariable String policyId) {
        service.delete(policyId);
        return ResponseEntity.noContent().build();
    }

    // Lifecycle transitions
    @PostMapping("/{policyId}/submit-review")
    public ResponseEntity<Policy> submitForReview(@PathVariable String policyId) {
        return ResponseEntity.ok(service.submitForReview(policyId));
    }

    @PostMapping("/{policyId}/approve")
    public ResponseEntity<Policy> approve(@PathVariable String policyId, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.approve(policyId, body.getOrDefault("approver", "DPO")));
    }

    @PostMapping("/{policyId}/publish")
    public ResponseEntity<Policy> publish(@PathVariable String policyId) {
        return ResponseEntity.ok(service.publish(policyId));
    }

    @PostMapping("/{policyId}/retire")
    public ResponseEntity<Policy> retire(@PathVariable String policyId) {
        return ResponseEntity.ok(service.retire(policyId));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(service.getStats());
    }
}
