package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "consent_templates")
public class ConsentTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sector_id", nullable = false)
    private Long sectorId;

    @Column(name = "purpose_id")
    private Long purposeId;

    @Column(nullable = false)
    private String name;

    private Integer version = 1;

    @Column(name = "form_schema", nullable = false, columnDefinition = "TEXT")
    private String formSchema;

    @Column(columnDefinition = "TEXT")
    private String translations;

    private Integer active = 1;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    public ConsentTemplate() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSectorId() { return sectorId; }
    public void setSectorId(Long s) { this.sectorId = s; }
    public Long getPurposeId() { return purposeId; }
    public void setPurposeId(Long p) { this.purposeId = p; }
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer v) { this.version = v; }
    public String getFormSchema() { return formSchema; }
    public void setFormSchema(String f) { this.formSchema = f; }
    public String getTranslations() { return translations; }
    public void setTranslations(String t) { this.translations = t; }
    public Integer getActive() { return active; }
    public void setActive(Integer a) { this.active = a; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String c) { this.createdAt = c; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String u) { this.updatedAt = u; }
}
