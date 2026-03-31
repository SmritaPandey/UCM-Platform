package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "assessment_questions")
public class AssessmentQuestion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_id", unique = true, nullable = false)
    private String questionId;

    @Column(name = "sector_code")
    private String sectorCode;

    @Column(nullable = false)
    private String category;

    @Column(name = "dpdp_section", nullable = false)
    private String dpdpSection;

    @Column(name = "dpdp_rule")
    private String dpdpRule;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "audio_text", columnDefinition = "TEXT")
    private String audioText;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String options;

    @Column(name = "correct_option", nullable = false)
    private Integer correctOption;

    private String difficulty = "MEDIUM";

    @Column(name = "impact_level")
    private String impactLevel = "HIGH";

    @Column(columnDefinition = "TEXT")
    private String remediation;

    private String hint;

    @Column(name = "iso_mapping")
    private String isoMapping;

    @Column(name = "gdpr_mapping")
    private String gdprMapping;

    @Column(name = "other_standards")
    private String otherStandards;

    @Column(name = "penalty_info")
    private String penaltyInfo;

    @Column(name = "sequence_order")
    private Integer sequenceOrder = 0;

    private Integer active = 1;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getQuestionId() { return questionId; }
    public void setQuestionId(String questionId) { this.questionId = questionId; }
    public String getSectorCode() { return sectorCode; }
    public void setSectorCode(String sectorCode) { this.sectorCode = sectorCode; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDpdpSection() { return dpdpSection; }
    public void setDpdpSection(String dpdpSection) { this.dpdpSection = dpdpSection; }
    public String getDpdpRule() { return dpdpRule; }
    public void setDpdpRule(String dpdpRule) { this.dpdpRule = dpdpRule; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public String getAudioText() { return audioText; }
    public void setAudioText(String audioText) { this.audioText = audioText; }
    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }
    public Integer getCorrectOption() { return correctOption; }
    public void setCorrectOption(Integer correctOption) { this.correctOption = correctOption; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getImpactLevel() { return impactLevel; }
    public void setImpactLevel(String impactLevel) { this.impactLevel = impactLevel; }
    public String getRemediation() { return remediation; }
    public void setRemediation(String remediation) { this.remediation = remediation; }
    public String getHint() { return hint; }
    public void setHint(String hint) { this.hint = hint; }
    public String getIsoMapping() { return isoMapping; }
    public void setIsoMapping(String isoMapping) { this.isoMapping = isoMapping; }
    public String getGdprMapping() { return gdprMapping; }
    public void setGdprMapping(String gdprMapping) { this.gdprMapping = gdprMapping; }
    public String getOtherStandards() { return otherStandards; }
    public void setOtherStandards(String otherStandards) { this.otherStandards = otherStandards; }
    public String getPenaltyInfo() { return penaltyInfo; }
    public void setPenaltyInfo(String penaltyInfo) { this.penaltyInfo = penaltyInfo; }
    public Integer getSequenceOrder() { return sequenceOrder; }
    public void setSequenceOrder(Integer sequenceOrder) { this.sequenceOrder = sequenceOrder; }
    public Integer getActive() { return active; }
    public void setActive(Integer active) { this.active = active; }
}
