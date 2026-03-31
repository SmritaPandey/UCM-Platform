package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "ai_decision_logs")
public class AIDecisionLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "decision_id", unique = true) private String decisionId;
    @Column(name = "model_id") private String modelId;
    @Column(name = "input_summary", columnDefinition = "TEXT") private String inputSummary;
    @Column(name = "output_summary", columnDefinition = "TEXT") private String outputSummary;
    private Double confidence;
    @Column(columnDefinition = "TEXT") private String explanation;
    @Column(name = "risk_impact") private String riskImpact;
    @Column(name = "data_subjects") private Integer dataSubjects = 0;
    @Column(name = "decision_at") private String decisionAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getDecisionId() { return decisionId; } public void setDecisionId(String v) { this.decisionId = v; }
    public String getModelId() { return modelId; } public void setModelId(String v) { this.modelId = v; }
    public String getInputSummary() { return inputSummary; } public void setInputSummary(String v) { this.inputSummary = v; }
    public String getOutputSummary() { return outputSummary; } public void setOutputSummary(String v) { this.outputSummary = v; }
    public Double getConfidence() { return confidence; } public void setConfidence(Double v) { this.confidence = v; }
    public String getExplanation() { return explanation; } public void setExplanation(String v) { this.explanation = v; }
    public String getRiskImpact() { return riskImpact; } public void setRiskImpact(String v) { this.riskImpact = v; }
    public Integer getDataSubjects() { return dataSubjects; } public void setDataSubjects(Integer v) { this.dataSubjects = v; }
    public String getDecisionAt() { return decisionAt; } public void setDecisionAt(String v) { this.decisionAt = v; }
}
