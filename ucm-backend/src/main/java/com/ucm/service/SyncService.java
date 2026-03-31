package com.ucm.service;

import com.ucm.model.ConsentRecord;
import com.ucm.model.DataUsageLog;
import com.ucm.model.BreachIncident;
import com.ucm.repository.ConsentRecordRepository;
import com.ucm.repository.DataUsageLogRepository;
import com.ucm.repository.BreachIncidentRepository;
import com.ucm.sync.EventBus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * Sync Service — Handles delta sync between backend, web, and mobile.
 * Uses timestamp-based watermarking for efficient sync.
 */
@Service
public class SyncService {

    private static final Logger log = LoggerFactory.getLogger(SyncService.class);

    private final ConsentRecordRepository consentRepo;
    private final DataUsageLogRepository usageRepo;
    private final BreachIncidentRepository breachRepo;
    private final EventBus eventBus;
    private final SimpMessagingTemplate messagingTemplate;

    // Sync watermarks per client
    private final Map<String, String> syncWatermarks = new HashMap<>();

    public SyncService(ConsentRecordRepository consentRepo,
                       DataUsageLogRepository usageRepo,
                       BreachIncidentRepository breachRepo,
                       EventBus eventBus,
                       SimpMessagingTemplate messagingTemplate) {
        this.consentRepo = consentRepo;
        this.usageRepo = usageRepo;
        this.breachRepo = breachRepo;
        this.eventBus = eventBus;
        this.messagingTemplate = messagingTemplate;

        // Subscribe to events and broadcast via WebSocket
        eventBus.subscribe(EventBus.CONSENT_CHANGE, event -> 
            messagingTemplate.convertAndSend("/topic/consent", event));
        eventBus.subscribe(EventBus.BREACH, event -> 
            messagingTemplate.convertAndSend("/topic/breach", event));
        eventBus.subscribe(EventBus.DATA_USAGE, event -> 
            messagingTemplate.convertAndSend("/topic/data-usage", event));
        eventBus.subscribe(EventBus.VALIDATION_ALERT, event -> 
            messagingTemplate.convertAndSend("/topic/alerts", event));
    }

    /**
     * Sync consent changes — returns consents modified since lastSync
     */
    public Map<String, Object> syncConsents(String clientId, String lastSync) {
        List<ConsentRecord> allConsents = consentRepo.findAll();
        
        List<ConsentRecord> delta;
        if (lastSync == null || lastSync.isEmpty()) {
            delta = allConsents;
        } else {
            delta = new ArrayList<>();
            for (ConsentRecord c : allConsents) {
                if (c.getUpdatedAt() != null && c.getUpdatedAt().compareTo(lastSync) > 0) {
                    delta.add(c);
                } else if (c.getCreatedAt() != null && c.getCreatedAt().compareTo(lastSync) > 0) {
                    delta.add(c);
                }
            }
        }

        String newWatermark = Instant.now().toString();
        syncWatermarks.put(clientId + ":consent", newWatermark);

        Map<String, Object> result = new HashMap<>();
        result.put("records", delta);
        result.put("count", delta.size());
        result.put("syncTimestamp", newWatermark);
        result.put("fullSync", lastSync == null || lastSync.isEmpty());
        return result;
    }

    /**
     * Sync data usage logs
     */
    public Map<String, Object> syncDataUsage(String clientId, String lastSync) {
        List<DataUsageLog> allLogs = usageRepo.findAll();

        List<DataUsageLog> delta;
        if (lastSync == null || lastSync.isEmpty()) {
            delta = allLogs;
        } else {
            delta = new ArrayList<>();
            for (DataUsageLog u : allLogs) {
                if (u.getCreatedAt() != null && u.getCreatedAt().compareTo(lastSync) > 0) {
                    delta.add(u);
                }
            }
        }

        String newWatermark = Instant.now().toString();
        syncWatermarks.put(clientId + ":usage", newWatermark);

        Map<String, Object> result = new HashMap<>();
        result.put("records", delta);
        result.put("count", delta.size());
        result.put("syncTimestamp", newWatermark);
        return result;
    }

    /**
     * Sync breach incidents
     */
    public Map<String, Object> syncBreaches(String clientId, String lastSync) {
        List<BreachIncident> all = breachRepo.findAll();

        List<BreachIncident> delta;
        if (lastSync == null || lastSync.isEmpty()) {
            delta = all;
        } else {
            delta = new ArrayList<>();
            for (BreachIncident b : all) {
                if (b.getUpdatedAt() != null && b.getUpdatedAt().compareTo(lastSync) > 0) {
                    delta.add(b);
                } else if (b.getCreatedAt() != null && b.getCreatedAt().compareTo(lastSync) > 0) {
                    delta.add(b);
                }
            }
        }

        String newWatermark = Instant.now().toString();
        syncWatermarks.put(clientId + ":breach", newWatermark);

        Map<String, Object> result = new HashMap<>();
        result.put("records", delta);
        result.put("count", delta.size());
        result.put("syncTimestamp", newWatermark);
        return result;
    }

    /**
     * Get sync status for a client
     */
    public Map<String, Object> getSyncStatus(String clientId) {
        Map<String, Object> status = new HashMap<>();
        status.put("clientId", clientId);
        status.put("consentWatermark", syncWatermarks.getOrDefault(clientId + ":consent", "never"));
        status.put("usageWatermark", syncWatermarks.getOrDefault(clientId + ":usage", "never"));
        status.put("breachWatermark", syncWatermarks.getOrDefault(clientId + ":breach", "never"));
        status.put("serverTime", Instant.now().toString());
        status.put("eventBusSubscribers", eventBus.getSubscriberCounts());
        return status;
    }

    /**
     * Broadcast a consent change event
     */
    public void notifyConsentChange(String consentId, String action) {
        Map<String, Object> event = new HashMap<>();
        event.put("consentId", consentId);
        event.put("action", action);
        eventBus.publish(EventBus.CONSENT_CHANGE, event);
    }

    /**
     * Broadcast a breach event
     */
    public void notifyBreach(String incidentId, String severity) {
        Map<String, Object> event = new HashMap<>();
        event.put("incidentId", incidentId);
        event.put("severity", severity);
        eventBus.publish(EventBus.BREACH, event);
    }
}
