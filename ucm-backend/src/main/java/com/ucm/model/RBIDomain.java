package com.ucm.model;

import jakarta.persistence.*;

/**
 * RBI Compliance Domain — Phase 5
 * Stores scores for 12 RBI Advisory 3/2026 compliance domains
 */
@Entity
@Table(name = "rbi_domains")
public class RBIDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "domain_code", nullable = false, unique = true)
    private String domainCode;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "compliance_score")
    private Double complianceScore = 0.0; // 0-100

    @Column(name = "maturity_level")
    private String maturityLevel = "INITIAL"; // INITIAL, DEVELOPING, DEFINED, MANAGED, OPTIMIZED

    @Column(name = "control_count")
    private Integer controlCount = 0;

    @Column(name = "implemented_count")
    private Integer implementedCount = 0;

    @Column(name = "raci_responsible")
    private String raciResponsible;

    @Column(name = "raci_accountable")
    private String raciAccountable;

    @Column(name = "raci_consulted")
    private String raciConsulted;

    @Column(name = "raci_informed")
    private String raciInformed;

    @Column(name = "last_assessed_at")
    private String lastAssessedAt;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDomainCode() { return domainCode; }
    public void setDomainCode(String domainCode) { this.domainCode = domainCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getComplianceScore() { return complianceScore; }
    public void setComplianceScore(Double complianceScore) { this.complianceScore = complianceScore; }
    public String getMaturityLevel() { return maturityLevel; }
    public void setMaturityLevel(String maturityLevel) { this.maturityLevel = maturityLevel; }
    public Integer getControlCount() { return controlCount; }
    public void setControlCount(Integer controlCount) { this.controlCount = controlCount; }
    public Integer getImplementedCount() { return implementedCount; }
    public void setImplementedCount(Integer implementedCount) { this.implementedCount = implementedCount; }
    public String getRaciResponsible() { return raciResponsible; }
    public void setRaciResponsible(String r) { this.raciResponsible = r; }
    public String getRaciAccountable() { return raciAccountable; }
    public void setRaciAccountable(String r) { this.raciAccountable = r; }
    public String getRaciConsulted() { return raciConsulted; }
    public void setRaciConsulted(String r) { this.raciConsulted = r; }
    public String getRaciInformed() { return raciInformed; }
    public void setRaciInformed(String r) { this.raciInformed = r; }
    public String getLastAssessedAt() { return lastAssessedAt; }
    public void setLastAssessedAt(String lastAssessedAt) { this.lastAssessedAt = lastAssessedAt; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
