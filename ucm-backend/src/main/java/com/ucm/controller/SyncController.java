package com.ucm.controller;

import com.ucm.service.SyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Sync Controller — REST endpoints for delta sync between backend, web, and mobile.
 * Works alongside WebSocket for real-time push.
 */
@RestController
@RequestMapping("/api/v1/sync")
@CrossOrigin(origins = "*")
public class SyncController {

    private final SyncService syncService;

    public SyncController(SyncService syncService) {
        this.syncService = syncService;
    }

    /**
     * Sync consent records — returns records modified since lastSync timestamp
     */
    @PostMapping("/consent")
    public ResponseEntity<Map<String, Object>> syncConsents(@RequestBody Map<String, String> request) {
        String clientId = request.getOrDefault("clientId", "default");
        String lastSync = request.get("lastSyncTimestamp");
        return ResponseEntity.ok(syncService.syncConsents(clientId, lastSync));
    }

    /**
     * Sync data usage logs
     */
    @PostMapping("/data-usage")
    public ResponseEntity<Map<String, Object>> syncDataUsage(@RequestBody Map<String, String> request) {
        String clientId = request.getOrDefault("clientId", "default");
        String lastSync = request.get("lastSyncTimestamp");
        return ResponseEntity.ok(syncService.syncDataUsage(clientId, lastSync));
    }

    /**
     * Sync breach incidents
     */
    @PostMapping("/breach")
    public ResponseEntity<Map<String, Object>> syncBreaches(@RequestBody Map<String, String> request) {
        String clientId = request.getOrDefault("clientId", "default");
        String lastSync = request.get("lastSyncTimestamp");
        return ResponseEntity.ok(syncService.syncBreaches(clientId, lastSync));
    }

    /**
     * Get sync status — watermarks and server time
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getSyncStatus(
            @RequestParam(defaultValue = "default") String clientId) {
        return ResponseEntity.ok(syncService.getSyncStatus(clientId));
    }

    /**
     * Notify consent change (for integration testing)
     */
    @PostMapping("/notify/consent")
    public ResponseEntity<Map<String, String>> notifyConsentChange(@RequestBody Map<String, String> request) {
        syncService.notifyConsentChange(request.get("consentId"), request.getOrDefault("action", "UPDATE"));
        return ResponseEntity.ok(Map.of("status", "notified"));
    }

    /**
     * Notify breach (for integration testing)
     */
    @PostMapping("/notify/breach")
    public ResponseEntity<Map<String, String>> notifyBreach(@RequestBody Map<String, String> request) {
        syncService.notifyBreach(request.get("incidentId"), request.getOrDefault("severity", "HIGH"));
        return ResponseEntity.ok(Map.of("status", "notified"));
    }
}
