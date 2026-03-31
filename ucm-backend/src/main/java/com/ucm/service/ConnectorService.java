package com.ucm.service;

import com.ucm.model.ApiConnector;
import com.ucm.repository.ApiConnectorRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * Connector Service — Phase 2
 * Manages external system connectors with sector-specific adapters
 */
@Service
public class ConnectorService {

    private final ApiConnectorRepository repo;

    public ConnectorService(ApiConnectorRepository repo) {
        this.repo = repo;
    }

    public ApiConnector register(ApiConnector connector) {
        connector.setConnectorId("CONN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        connector.setCreatedAt(Instant.now().toString());
        connector.setUpdatedAt(connector.getCreatedAt());
        connector.setHealthStatus("UNKNOWN");
        return repo.save(connector);
    }

    public List<ApiConnector> listAll() { return repo.findAll(); }

    public List<ApiConnector> listBySector(String sectorCode) { return repo.findBySectorCode(sectorCode); }

    public Optional<ApiConnector> getById(String connectorId) { return repo.findByConnectorId(connectorId); }

    public Map<String, Object> testConnector(String connectorId) {
        Map<String, Object> result = new HashMap<>();
        Optional<ApiConnector> opt = repo.findByConnectorId(connectorId);
        if (opt.isEmpty()) {
            result.put("status", "NOT_FOUND");
            return result;
        }
        ApiConnector c = opt.get();
        // Simulate connectivity test
        c.setHealthStatus("HEALTHY");
        c.setUpdatedAt(Instant.now().toString());
        repo.save(c);
        result.put("status", "HEALTHY");
        result.put("connectorId", connectorId);
        result.put("name", c.getName());
        result.put("latencyMs", 45 + new Random().nextInt(100));
        result.put("testedAt", Instant.now().toString());
        return result;
    }

    public Map<String, Object> triggerSync(String connectorId) {
        Map<String, Object> result = new HashMap<>();
        Optional<ApiConnector> opt = repo.findByConnectorId(connectorId);
        if (opt.isEmpty()) {
            result.put("status", "NOT_FOUND");
            return result;
        }
        ApiConnector c = opt.get();
        c.setSyncCount(c.getSyncCount() + 1);
        c.setLastSyncAt(Instant.now().toString());
        c.setUpdatedAt(c.getLastSyncAt());
        repo.save(c);
        result.put("status", "SYNC_COMPLETE");
        result.put("connectorId", connectorId);
        result.put("syncCount", c.getSyncCount());
        result.put("recordsSynced", 10 + new Random().nextInt(90));
        return result;
    }

    public Map<String, Object> getDashboard() {
        List<ApiConnector> all = repo.findAll();
        long healthy = all.stream().filter(c -> "HEALTHY".equals(c.getHealthStatus())).count();
        long active = all.stream().filter(c -> "ACTIVE".equals(c.getStatus())).count();
        Map<String, Long> bySector = new HashMap<>();
        for (ApiConnector c : all) {
            bySector.merge(c.getSectorCode(), 1L, Long::sum);
        }
        return Map.of(
            "total", all.size(),
            "healthy", healthy,
            "active", active,
            "bySector", bySector,
            "connectors", all
        );
    }
}
