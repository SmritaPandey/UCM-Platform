package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "credit_score_history")
public class CreditScoreHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "history_id", unique = true) private String historyId;
    @Column(name = "score_id") private String scoreId;
    @Column(name = "fiduciary_id") private Long fiduciaryId;
    @Column(name = "score_value") private Double scoreValue;
    @Column(name = "risk_level") private String riskLevel;
    @Column(name = "change_reason") private String changeReason;
    @Column(name = "recorded_at") private String recordedAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getHistoryId() { return historyId; } public void setHistoryId(String v) { this.historyId = v; }
    public String getScoreId() { return scoreId; } public void setScoreId(String v) { this.scoreId = v; }
    public Long getFiduciaryId() { return fiduciaryId; } public void setFiduciaryId(Long v) { this.fiduciaryId = v; }
    public Double getScoreValue() { return scoreValue; } public void setScoreValue(Double v) { this.scoreValue = v; }
    public String getRiskLevel() { return riskLevel; } public void setRiskLevel(String v) { this.riskLevel = v; }
    public String getChangeReason() { return changeReason; } public void setChangeReason(String v) { this.changeReason = v; }
    public String getRecordedAt() { return recordedAt; } public void setRecordedAt(String v) { this.recordedAt = v; }
}
