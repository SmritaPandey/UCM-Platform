package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "sector_configurations")
public class SectorConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sector_id", nullable = false)
    private Long sectorId;

    @Column(name = "consent_methods", nullable = false, columnDefinition = "TEXT")
    private String consentMethods; // JSON array

    @Column(name = "required_fields", nullable = false, columnDefinition = "TEXT")
    private String requiredFields; // JSON array

    @Column(name = "optional_fields", columnDefinition = "TEXT")
    private String optionalFields; // JSON array

    @Column(name = "regulatory_refs", columnDefinition = "TEXT")
    private String regulatoryRefs; // JSON array

    @Column(name = "template_config", columnDefinition = "TEXT")
    private String templateConfig; // JSON

    @Column(name = "data_retention_days")
    private Integer dataRetentionDays = 365;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    public SectorConfiguration() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSectorId() { return sectorId; }
    public void setSectorId(Long sectorId) { this.sectorId = sectorId; }

    public String getConsentMethods() { return consentMethods; }
    public void setConsentMethods(String consentMethods) { this.consentMethods = consentMethods; }

    public String getRequiredFields() { return requiredFields; }
    public void setRequiredFields(String requiredFields) { this.requiredFields = requiredFields; }

    public String getOptionalFields() { return optionalFields; }
    public void setOptionalFields(String optionalFields) { this.optionalFields = optionalFields; }

    public String getRegulatoryRefs() { return regulatoryRefs; }
    public void setRegulatoryRefs(String regulatoryRefs) { this.regulatoryRefs = regulatoryRefs; }

    public String getTemplateConfig() { return templateConfig; }
    public void setTemplateConfig(String templateConfig) { this.templateConfig = templateConfig; }

    public Integer getDataRetentionDays() { return dataRetentionDays; }
    public void setDataRetentionDays(Integer dataRetentionDays) { this.dataRetentionDays = dataRetentionDays; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
