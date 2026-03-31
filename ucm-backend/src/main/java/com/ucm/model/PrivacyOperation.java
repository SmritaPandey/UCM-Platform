package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "privacy_operations")
public class PrivacyOperation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "operation_id", unique = true) private String operationId;
    @Column(name = "operation_type") private String operationType;
    @Column(name = "dataset_id") private String datasetId;
    @Column(name = "input_summary", columnDefinition = "TEXT") private String inputSummary;
    @Column(name = "output_summary", columnDefinition = "TEXT") private String outputSummary;
    @Column(name = "privacy_budget") private Double privacyBudget;
    private Double epsilon;
    @Column(name = "noise_type") private String noiseType;
    private Integer participants = 1;
    private String status = "COMPLETED";
    @Column(name = "performed_by") private String performedBy;
    @Column(name = "created_at") private String createdAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getOperationId() { return operationId; } public void setOperationId(String v) { this.operationId = v; }
    public String getOperationType() { return operationType; } public void setOperationType(String v) { this.operationType = v; }
    public String getDatasetId() { return datasetId; } public void setDatasetId(String v) { this.datasetId = v; }
    public String getInputSummary() { return inputSummary; } public void setInputSummary(String v) { this.inputSummary = v; }
    public String getOutputSummary() { return outputSummary; } public void setOutputSummary(String v) { this.outputSummary = v; }
    public Double getPrivacyBudget() { return privacyBudget; } public void setPrivacyBudget(Double v) { this.privacyBudget = v; }
    public Double getEpsilon() { return epsilon; } public void setEpsilon(Double v) { this.epsilon = v; }
    public String getNoiseType() { return noiseType; } public void setNoiseType(String v) { this.noiseType = v; }
    public Integer getParticipants() { return participants; } public void setParticipants(Integer v) { this.participants = v; }
    public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    public String getPerformedBy() { return performedBy; } public void setPerformedBy(String v) { this.performedBy = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
}
