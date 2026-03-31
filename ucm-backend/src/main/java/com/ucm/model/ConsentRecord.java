package com.ucm.model;

import com.ucm.model.enums.CaptureMode;
import com.ucm.model.enums.ConsentStatus;
import jakarta.persistence.*;

@Entity
@Table(name = "consent_records")
public class ConsentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "consent_id", nullable = false, unique = true)
    private String consentId;

    @Column(name = "principal_id", nullable = false)
    private Long principalId;

    @Column(name = "fiduciary_id")
    private Long fiduciaryId;

    @Column(name = "sector_id", nullable = false)
    private Long sectorId;

    @Column(name = "purpose_id")
    private Long purposeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConsentStatus status = ConsentStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "capture_mode", nullable = false)
    private CaptureMode captureMode = CaptureMode.TEXT;

    @Column(name = "data_categories", columnDefinition = "TEXT")
    private String dataCategories; // JSON array

    @Column(name = "consent_text", columnDefinition = "TEXT")
    private String consentText;

    @Column(nullable = false)
    private String language = "en";

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "device_info")
    private String deviceInfo;

    private String channel;

    @Column(name = "granted_at")
    private String grantedAt;

    @Column(name = "revoked_at")
    private String revokedAt;

    @Column(name = "expires_at")
    private String expiresAt;

    private Integer version = 1;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    public ConsentRecord() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getConsentId() { return consentId; }
    public void setConsentId(String consentId) { this.consentId = consentId; }

    public Long getPrincipalId() { return principalId; }
    public void setPrincipalId(Long principalId) { this.principalId = principalId; }

    public Long getFiduciaryId() { return fiduciaryId; }
    public void setFiduciaryId(Long fiduciaryId) { this.fiduciaryId = fiduciaryId; }

    public Long getSectorId() { return sectorId; }
    public void setSectorId(Long sectorId) { this.sectorId = sectorId; }

    public Long getPurposeId() { return purposeId; }
    public void setPurposeId(Long purposeId) { this.purposeId = purposeId; }

    public ConsentStatus getStatus() { return status; }
    public void setStatus(ConsentStatus status) { this.status = status; }

    public CaptureMode getCaptureMode() { return captureMode; }
    public void setCaptureMode(CaptureMode captureMode) { this.captureMode = captureMode; }

    public String getDataCategories() { return dataCategories; }
    public void setDataCategories(String dataCategories) { this.dataCategories = dataCategories; }

    public String getConsentText() { return consentText; }
    public void setConsentText(String consentText) { this.consentText = consentText; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getDeviceInfo() { return deviceInfo; }
    public void setDeviceInfo(String deviceInfo) { this.deviceInfo = deviceInfo; }

    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }

    public String getGrantedAt() { return grantedAt; }
    public void setGrantedAt(String grantedAt) { this.grantedAt = grantedAt; }

    public String getRevokedAt() { return revokedAt; }
    public void setRevokedAt(String revokedAt) { this.revokedAt = revokedAt; }

    public String getExpiresAt() { return expiresAt; }
    public void setExpiresAt(String expiresAt) { this.expiresAt = expiresAt; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
