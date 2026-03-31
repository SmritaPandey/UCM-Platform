package com.ucm.model;

import jakarta.persistence.*;

/**
 * API Connector configuration for external system integration — Phase 2
 */
@Entity
@Table(name = "api_connectors")
public class ApiConnector {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "connector_id", nullable = false, unique = true)
    private String connectorId;

    @Column(nullable = false)
    private String name;

    @Column(name = "sector_code", nullable = false)
    private String sectorCode; // BFSI, HEALTHCARE, INSURANCE, TELECOM, GOVERNMENT

    @Column(name = "connector_type", nullable = false)
    private String connectorType; // REST, SOAP, GRPC, FILE

    @Column(name = "base_url")
    private String baseUrl;

    @Column(name = "api_key_hash")
    private String apiKeyHash;

    @Column(name = "auth_type")
    private String authType = "NONE"; // NONE, API_KEY, OAUTH2, JWT, MUTUAL_TLS

    @Column(name = "config_json", columnDefinition = "TEXT")
    private String configJson; // JSON config for connector-specific settings

    @Column(name = "health_status")
    private String healthStatus = "UNKNOWN"; // UNKNOWN, HEALTHY, DEGRADED, DOWN

    @Column(name = "last_sync_at")
    private String lastSyncAt;

    @Column(name = "sync_count")
    private Integer syncCount = 0;

    @Column(nullable = false)
    private String status = "ACTIVE"; // ACTIVE, DISABLED, ERROR

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getConnectorId() { return connectorId; }
    public void setConnectorId(String connectorId) { this.connectorId = connectorId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSectorCode() { return sectorCode; }
    public void setSectorCode(String sectorCode) { this.sectorCode = sectorCode; }
    public String getConnectorType() { return connectorType; }
    public void setConnectorType(String connectorType) { this.connectorType = connectorType; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getApiKeyHash() { return apiKeyHash; }
    public void setApiKeyHash(String apiKeyHash) { this.apiKeyHash = apiKeyHash; }
    public String getAuthType() { return authType; }
    public void setAuthType(String authType) { this.authType = authType; }
    public String getConfigJson() { return configJson; }
    public void setConfigJson(String configJson) { this.configJson = configJson; }
    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
    public String getLastSyncAt() { return lastSyncAt; }
    public void setLastSyncAt(String lastSyncAt) { this.lastSyncAt = lastSyncAt; }
    public Integer getSyncCount() { return syncCount; }
    public void setSyncCount(Integer syncCount) { this.syncCount = syncCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
