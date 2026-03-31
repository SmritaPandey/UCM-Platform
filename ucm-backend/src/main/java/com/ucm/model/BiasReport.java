package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "bias_reports")
public class BiasReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "report_id", unique = true) private String reportId;
    @Column(name = "model_id") private String modelId;
    @Column(name = "bias_type") private String biasType;
    @Column(name = "affected_group") private String affectedGroup;
    @Column(name = "disparity_score") private Double disparityScore;
    private String severity = "MEDIUM";
    @Column(columnDefinition = "TEXT") private String remediation;
    private String status = "DETECTED";
    @Column(name = "detected_at") private String detectedAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getReportId() { return reportId; } public void setReportId(String v) { this.reportId = v; }
    public String getModelId() { return modelId; } public void setModelId(String v) { this.modelId = v; }
    public String getBiasType() { return biasType; } public void setBiasType(String v) { this.biasType = v; }
    public String getAffectedGroup() { return affectedGroup; } public void setAffectedGroup(String v) { this.affectedGroup = v; }
    public Double getDisparityScore() { return disparityScore; } public void setDisparityScore(Double v) { this.disparityScore = v; }
    public String getSeverity() { return severity; } public void setSeverity(String v) { this.severity = v; }
    public String getRemediation() { return remediation; } public void setRemediation(String v) { this.remediation = v; }
    public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    public String getDetectedAt() { return detectedAt; } public void setDetectedAt(String v) { this.detectedAt = v; }
}
