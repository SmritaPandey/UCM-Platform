package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "ai_models")
public class AIModel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "model_id", unique = true) private String modelId;
    @Column(name = "model_name") private String modelName;
    @Column(name = "model_version") private String modelVersion;
    @Column(name = "model_type") private String modelType;
    @Column(columnDefinition = "TEXT") private String purpose;
    @Column(name = "dataset_info", columnDefinition = "TEXT") private String datasetInfo;
    @Column(name = "risk_level") private String riskLevel = "MEDIUM";
    private String owner;
    private String status = "REGISTERED";
    private Double accuracy;
    @Column(name = "fairness_score") private Double fairnessScore;
    @Column(name = "created_at") private String createdAt;
    @Column(name = "updated_at") private String updatedAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getModelId() { return modelId; } public void setModelId(String v) { this.modelId = v; }
    public String getModelName() { return modelName; } public void setModelName(String v) { this.modelName = v; }
    public String getModelVersion() { return modelVersion; } public void setModelVersion(String v) { this.modelVersion = v; }
    public String getModelType() { return modelType; } public void setModelType(String v) { this.modelType = v; }
    public String getPurpose() { return purpose; } public void setPurpose(String v) { this.purpose = v; }
    public String getDatasetInfo() { return datasetInfo; } public void setDatasetInfo(String v) { this.datasetInfo = v; }
    public String getRiskLevel() { return riskLevel; } public void setRiskLevel(String v) { this.riskLevel = v; }
    public String getOwner() { return owner; } public void setOwner(String v) { this.owner = v; }
    public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    public Double getAccuracy() { return accuracy; } public void setAccuracy(Double v) { this.accuracy = v; }
    public Double getFairnessScore() { return fairnessScore; } public void setFairnessScore(Double v) { this.fairnessScore = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
    public String getUpdatedAt() { return updatedAt; } public void setUpdatedAt(String v) { this.updatedAt = v; }
}
