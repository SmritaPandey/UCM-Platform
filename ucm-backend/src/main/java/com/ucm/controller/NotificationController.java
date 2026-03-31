package com.ucm.controller;

import com.ucm.service.ConsentNotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final ConsentNotificationService service;
    public NotificationController(ConsentNotificationService service) { this.service = service; }

    @PostMapping("/send")
    public ResponseEntity<?> send(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(service.notify(
            Long.valueOf(req.get("principalId").toString()),
            Long.valueOf(req.getOrDefault("fiduciaryId", 0).toString()),
            (String) req.get("consentId"), (String) req.get("eventType"),
            (String) req.get("title"), (String) req.get("message"),
            (String) req.getOrDefault("severity", "INFO")));
    }

    @GetMapping("/principal/{id}")
    public ResponseEntity<?> getForPrincipal(@PathVariable Long id) { return ResponseEntity.ok(service.getForPrincipal(id)); }

    @GetMapping("/unread/{principalId}")
    public ResponseEntity<?> getUnread(@PathVariable Long principalId) { return ResponseEntity.ok(service.getUnread(principalId)); }

    @PutMapping("/read/{id}")
    public ResponseEntity<?> markRead(@PathVariable Long id) { service.markRead(id); return ResponseEntity.ok(Map.of("status", "read")); }

    @PutMapping("/read-all/{principalId}")
    public ResponseEntity<?> markAllRead(@PathVariable Long principalId) { service.markAllRead(principalId); return ResponseEntity.ok(Map.of("status", "all read")); }

    @GetMapping
    public ResponseEntity<?> getAll() { return ResponseEntity.ok(service.getAll()); }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() { return ResponseEntity.ok(service.getStats()); }
}
