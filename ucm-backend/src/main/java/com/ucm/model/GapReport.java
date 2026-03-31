package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "gap_reports")
public class GapReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_id", unique = true, nullable = false)
    private String reportId;

    @Column(name = "session_id", nullable = false)
    private String sessionId;

    @Column(name = "fiduciary_id")
    private Long fiduciaryId;

    @Column(name = "sector_code", nullable = false)
    private String sectorCode;

    @Column(name = "total_questions")
    private Integer totalQuestions;

    @Column(name = "correct_answers")
    private Integer correctAnswers;

    @Column(name = "compliance_score")
    private Double complianceScore;

    @Column(name = "risk_rating")
    private String riskRating;

    @Column(name = "gap_summary", columnDefinition = "TEXT")
    private String gapSummary;

    @Column(name = "remediation_plan", columnDefinition = "TEXT")
    private String remediationPlan;

    @Column(name = "iso_mapping", columnDefinition = "TEXT")
    private String isoMapping;

    @Column(name = "gdpr_mapping", columnDefinition = "TEXT")
    private String gdprMapping;

    @Column(name = "other_standards_mapping", columnDefinition = "TEXT")
    private String otherStandardsMapping;

    @Column(name = "certificate_level")
    private String certificateLevel;

    @Column(name = "certificate_data", columnDefinition = "TEXT")
    private String certificateData;

    @Column(name = "report_format")
    private String reportFormat = "JSON";

    @Column(name = "generated_at")
    private String generatedAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getReportId() { return reportId; }
    public void setReportId(String reportId) { this.reportId = reportId; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public Long getFiduciaryId() { return fiduciaryId; }
    public void setFiduciaryId(Long fiduciaryId) { this.fiduciaryId = fiduciaryId; }
    public String getSectorCode() { return sectorCode; }
    public void setSectorCode(String sectorCode) { this.sectorCode = sectorCode; }
    public Integer getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }
    public Integer getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(Integer correctAnswers) { this.correctAnswers = correctAnswers; }
    public Double getComplianceScore() { return complianceScore; }
    public void setComplianceScore(Double complianceScore) { this.complianceScore = complianceScore; }
    public String getRiskRating() { return riskRating; }
    public void setRiskRating(String riskRating) { this.riskRating = riskRating; }
    public String getGapSummary() { return gapSummary; }
    public void setGapSummary(String gapSummary) { this.gapSummary = gapSummary; }
    public String getRemediationPlan() { return remediationPlan; }
    public void setRemediationPlan(String remediationPlan) { this.remediationPlan = remediationPlan; }
    public String getIsoMapping() { return isoMapping; }
    public void setIsoMapping(String isoMapping) { this.isoMapping = isoMapping; }
    public String getGdprMapping() { return gdprMapping; }
    public void setGdprMapping(String gdprMapping) { this.gdprMapping = gdprMapping; }
    public String getOtherStandardsMapping() { return otherStandardsMapping; }
    public void setOtherStandardsMapping(String otherStandardsMapping) { this.otherStandardsMapping = otherStandardsMapping; }
    public String getCertificateLevel() { return certificateLevel; }
    public void setCertificateLevel(String certificateLevel) { this.certificateLevel = certificateLevel; }
    public String getCertificateData() { return certificateData; }
    public void setCertificateData(String certificateData) { this.certificateData = certificateData; }
    public String getReportFormat() { return reportFormat; }
    public void setReportFormat(String reportFormat) { this.reportFormat = reportFormat; }
    public String getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(String generatedAt) { this.generatedAt = generatedAt; }
}
