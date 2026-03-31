package com.ucm.model;

import jakarta.persistence.*;


@Entity
@Table(name = "compliance_mappings")
public class ComplianceMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "compliance_ref_id", nullable = false, unique = true)
    private String complianceRefId;

    @Column(name = "feature_module", nullable = false)
    private String featureModule;

    @Column(name = "system_action", nullable = false)
    private String systemAction;

    @Column(name = "dpdp_section", nullable = false)
    private String dpdpSection;

    @Column(name = "dpdp_clause")
    private String dpdpClause;

    @Column(name = "legal_justification", nullable = false)
    private String legalJustification;

    @Column(name = "gdpr_mapping")
    private String gdprMapping;

    @Column(name = "machine_readable")
    private String machineReadable;

    @Column(name = "active")
    private Integer active = 1;

    @Column(name = "created_at")
    private String createdAt;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getComplianceRefId() { return complianceRefId; }
    public void setComplianceRefId(String complianceRefId) { this.complianceRefId = complianceRefId; }
    public String getFeatureModule() { return featureModule; }
    public void setFeatureModule(String featureModule) { this.featureModule = featureModule; }
    public String getSystemAction() { return systemAction; }
    public void setSystemAction(String systemAction) { this.systemAction = systemAction; }
    public String getDpdpSection() { return dpdpSection; }
    public void setDpdpSection(String dpdpSection) { this.dpdpSection = dpdpSection; }
    public String getDpdpClause() { return dpdpClause; }
    public void setDpdpClause(String dpdpClause) { this.dpdpClause = dpdpClause; }
    public String getLegalJustification() { return legalJustification; }
    public void setLegalJustification(String legalJustification) { this.legalJustification = legalJustification; }
    public String getGdprMapping() { return gdprMapping; }
    public void setGdprMapping(String gdprMapping) { this.gdprMapping = gdprMapping; }
    public String getMachineReadable() { return machineReadable; }
    public void setMachineReadable(String machineReadable) { this.machineReadable = machineReadable; }
    public Integer getActive() { return active; }
    public void setActive(Integer active) { this.active = active; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
