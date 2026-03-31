package com.ucm.controller;

import com.ucm.model.RightsRequest;
import com.ucm.model.Grievance;
import com.ucm.service.RightsGrievanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class RightsGrievanceController {

    private final RightsGrievanceService service;

    public RightsGrievanceController(RightsGrievanceService service) {
        this.service = service;
    }

    // --- Data Principal Rights ---

    @PostMapping("/rights/request")
    public ResponseEntity<RightsRequest> submitRequest(@RequestBody RightsRequest request) {
        return ResponseEntity.ok(service.submitRightsRequest(request));
    }

    @GetMapping("/rights/principal/{principalId}")
    public ResponseEntity<List<RightsRequest>> getRequestsByPrincipal(@PathVariable Long principalId) {
        return ResponseEntity.ok(service.getRightsByPrincipal(principalId));
    }

    @GetMapping("/rights/requests")
    public ResponseEntity<List<RightsRequest>> getAllRequests() {
        return ResponseEntity.ok(service.getAllRequests());
    }

    @PostMapping("/rights/{requestId}/acknowledge")
    public ResponseEntity<RightsRequest> acknowledge(@PathVariable String requestId) {
        return ResponseEntity.ok(service.acknowledgeRequest(requestId));
    }

    @PostMapping("/rights/{requestId}/complete")
    public ResponseEntity<RightsRequest> complete(@PathVariable String requestId, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.completeRequest(requestId, body.getOrDefault("response", "")));
    }

    @PostMapping("/rights/{requestId}/reject")
    public ResponseEntity<RightsRequest> reject(@PathVariable String requestId, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.rejectRequest(requestId, body.getOrDefault("reason", "")));
    }

    // --- Grievance Redressal ---

    @PostMapping("/grievances")
    public ResponseEntity<Grievance> submitGrievance(@RequestBody Grievance grievance) {
        return ResponseEntity.ok(service.submitGrievance(grievance));
    }

    @GetMapping("/grievances")
    public ResponseEntity<List<Grievance>> getAllGrievances() {
        return ResponseEntity.ok(service.getAllGrievances());
    }

    @GetMapping("/grievances/principal/{principalId}")
    public ResponseEntity<List<Grievance>> getGrievancesByPrincipal(@PathVariable Long principalId) {
        return ResponseEntity.ok(service.getGrievancesByPrincipal(principalId));
    }

    @GetMapping("/grievances/status/{status}")
    public ResponseEntity<List<Grievance>> getGrievancesByStatus(@PathVariable String status) {
        return ResponseEntity.ok(service.getByStatus(status));
    }

    @PostMapping("/grievances/{grievanceId}/escalate-dpo")
    public ResponseEntity<Grievance> escalateToDpo(@PathVariable String grievanceId, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.escalateToDpo(grievanceId, body.getOrDefault("reason", "")));
    }

    @PostMapping("/grievances/{grievanceId}/escalate-regulator")
    public ResponseEntity<Grievance> escalateToRegulator(@PathVariable String grievanceId, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.escalateToRegulator(grievanceId, body.getOrDefault("reason", "")));
    }

    @PostMapping("/grievances/{grievanceId}/resolve")
    public ResponseEntity<Grievance> resolve(@PathVariable String grievanceId, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.resolveGrievance(grievanceId, body.getOrDefault("resolution", "")));
    }

    // --- Stats ---

    @GetMapping("/rights-grievance/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(service.getStats());
    }
}
