package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "standard_mappings")
public class StandardMapping {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "mapping_id", unique = true) private String mappingId;
    @Column(name = "source_standard") private String sourceStandard;
    @Column(name = "source_section") private String sourceSection;
    @Column(name = "target_standard") private String targetStandard;
    @Column(name = "target_section") private String targetSection;
    private String equivalence = "EQUIVALENT";
    @Column(columnDefinition = "TEXT") private String notes;
    @Column(name = "created_at") private String createdAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getMappingId() { return mappingId; } public void setMappingId(String v) { this.mappingId = v; }
    public String getSourceStandard() { return sourceStandard; } public void setSourceStandard(String v) { this.sourceStandard = v; }
    public String getSourceSection() { return sourceSection; } public void setSourceSection(String v) { this.sourceSection = v; }
    public String getTargetStandard() { return targetStandard; } public void setTargetStandard(String v) { this.targetStandard = v; }
    public String getTargetSection() { return targetSection; } public void setTargetSection(String v) { this.targetSection = v; }
    public String getEquivalence() { return equivalence; } public void setEquivalence(String v) { this.equivalence = v; }
    public String getNotes() { return notes; } public void setNotes(String v) { this.notes = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
}
