package com.ucm.sync;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * In-memory Event Bus for platform-wide event pub/sub.
 * Supports: CONSENT_CHANGE, DATA_USAGE, BREACH, POLICY_UPDATE, SYNC_REQUEST, 
 *           PII_SCAN, VALIDATION_ALERT, RBI_ASSESS
 */
@Component
public class EventBus {

    private static final Logger log = LoggerFactory.getLogger(EventBus.class);

    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Consumer<Map<String, Object>>>> listeners 
        = new ConcurrentHashMap<>();

    private final CopyOnWriteArrayList<Map<String, Object>> recentEvents = new CopyOnWriteArrayList<>();
    private static final int MAX_RECENT = 500;

    // Event type constants
    public static final String CONSENT_CHANGE = "CONSENT_CHANGE";
    public static final String DATA_USAGE = "DATA_USAGE";
    public static final String BREACH = "BREACH";
    public static final String POLICY_UPDATE = "POLICY_UPDATE";
    public static final String SYNC_REQUEST = "SYNC_REQUEST";
    public static final String PII_SCAN = "PII_SCAN";
    public static final String VALIDATION_ALERT = "VALIDATION_ALERT";
    public static final String RBI_ASSESS = "RBI_ASSESS";

    /**
     * Subscribe to an event type
     */
    public void subscribe(String eventType, Consumer<Map<String, Object>> handler) {
        listeners.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>()).add(handler);
        log.debug("Subscriber added for event type: {}", eventType);
    }

    /**
     * Publish an event to all subscribers
     */
    public void publish(String eventType, Map<String, Object> eventData) {
        Map<String, Object> envelope = new HashMap<>(eventData);
        envelope.put("eventType", eventType);
        envelope.put("timestamp", java.time.Instant.now().toString());
        envelope.put("eventId", UUID.randomUUID().toString());

        // Store in recent events
        recentEvents.add(envelope);
        if (recentEvents.size() > MAX_RECENT) {
            recentEvents.remove(0);
        }

        // Notify subscribers
        CopyOnWriteArrayList<Consumer<Map<String, Object>>> handlers = listeners.get(eventType);
        if (handlers != null) {
            for (Consumer<Map<String, Object>> handler : handlers) {
                try {
                    handler.accept(envelope);
                } catch (Exception e) {
                    log.error("Error in event handler for {}: {}", eventType, e.getMessage());
                }
            }
        }
        log.debug("Published event: {} with {} subscribers", eventType, handlers != null ? handlers.size() : 0);
    }

    /**
     * Get recent events, optionally filtered by type
     */
    public List<Map<String, Object>> getRecentEvents(String eventType, int limit) {
        if (eventType == null || eventType.isEmpty()) {
            int start = Math.max(0, recentEvents.size() - limit);
            return new ArrayList<>(recentEvents.subList(start, recentEvents.size()));
        }
        List<Map<String, Object>> filtered = new ArrayList<>();
        for (int i = recentEvents.size() - 1; i >= 0 && filtered.size() < limit; i--) {
            if (eventType.equals(recentEvents.get(i).get("eventType"))) {
                filtered.add(recentEvents.get(i));
            }
        }
        Collections.reverse(filtered);
        return filtered;
    }

    /**
     * Get subscriber count for monitoring
     */
    public Map<String, Integer> getSubscriberCounts() {
        Map<String, Integer> counts = new HashMap<>();
        listeners.forEach((type, list) -> counts.put(type, list.size()));
        return counts;
    }
}
