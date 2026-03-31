package com.ucm.controller;

import com.ucm.model.BreachIncident;
import com.ucm.repository.BreachIncidentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/v1/breaches")
@CrossOrigin(origins = "*")
public class BreachController {

    @Autowired
    private BreachIncidentRepository breachRepo;

    private static final DateTimeFormatter DTF = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @GetMapping
    public List<BreachIncident> getAll() {
        return breachRepo.findAll();
    }

    @GetMapping("/{incidentId}")
    public ResponseEntity<BreachIncident> getById(@PathVariable String incidentId) {
        return breachRepo.findByIncidentId(incidentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public BreachIncident create(@RequestBody BreachIncident breach) {
        breach.setIncidentId("BRH-" + String.format("%04d", System.currentTimeMillis() % 10000));
        breach.setStatus("DETECTED");
        breach.setCreatedAt(LocalDateTime.now().format(DTF));
        breach.setUpdatedAt(breach.getCreatedAt());
        breach.setDetectedAt(breach.getDetectedAt() != null ? breach.getDetectedAt() : breach.getCreatedAt());
        return breachRepo.save(breach);
    }

    @PutMapping("/{incidentId}")
    public ResponseEntity<BreachIncident> update(@PathVariable String incidentId, @RequestBody BreachIncident updates) {
        return breachRepo.findByIncidentId(incidentId).map(b -> {
            if (updates.getSeverity() != null) b.setSeverity(updates.getSeverity());
            if (updates.getDescription() != null) b.setDescription(updates.getDescription());
            if (updates.getDataCategories() != null) b.setDataCategories(updates.getDataCategories());
            if (updates.getAffectedCount() != null) b.setAffectedCount(updates.getAffectedCount());
            if (updates.getStatus() != null) b.setStatus(updates.getStatus());
            if (updates.getNotificationSent() != null) b.setNotificationSent(updates.getNotificationSent());
            if (updates.getNotificationLang() != null) b.setNotificationLang(updates.getNotificationLang());
            if (updates.getNotificationMode() != null) b.setNotificationMode(updates.getNotificationMode());
            b.setUpdatedAt(LocalDateTime.now().format(DTF));
            return ResponseEntity.ok(breachRepo.save(b));
        }).orElse(ResponseEntity.notFound().build());
    }

    // Lifecycle transitions
    @PostMapping("/{incidentId}/notify-dpb")
    public ResponseEntity<BreachIncident> notifyDPB(@PathVariable String incidentId) {
        return breachRepo.findByIncidentId(incidentId).map(b -> {
            b.setStatus("REPORTED_TO_DPB");
            b.setReportedAt(LocalDateTime.now().format(DTF));
            b.setUpdatedAt(LocalDateTime.now().format(DTF));
            return ResponseEntity.ok(breachRepo.save(b));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{incidentId}/notify-principals")
    public ResponseEntity<BreachIncident> notifyPrincipals(@PathVariable String incidentId) {
        return breachRepo.findByIncidentId(incidentId).map(b -> {
            b.setStatus("PRINCIPALS_NOTIFIED");
            b.setNotificationSent(1);
            b.setUpdatedAt(LocalDateTime.now().format(DTF));
            return ResponseEntity.ok(breachRepo.save(b));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{incidentId}/resolve")
    public ResponseEntity<BreachIncident> resolve(@PathVariable String incidentId) {
        return breachRepo.findByIncidentId(incidentId).map(b -> {
            b.setStatus("RESOLVED");
            b.setResolvedAt(LocalDateTime.now().format(DTF));
            b.setUpdatedAt(LocalDateTime.now().format(DTF));
            return ResponseEntity.ok(breachRepo.save(b));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{incidentId}")
    public ResponseEntity<?> delete(@PathVariable String incidentId) {
        return breachRepo.findByIncidentId(incidentId).map(b -> {
            breachRepo.delete(b);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
