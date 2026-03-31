package com.ucm.service;

import com.ucm.model.*;
import com.ucm.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

/**
 * AI Governance & Accountability Engine
 * Tracks AI model registry, decision logs, bias detection, and explainability.
 * DPDP Act 2023 compliant — ensures transparent AI decision-making.
 */
@Service
public class AIGovernanceService {

    private final AIModelRepository modelRepo;
    private final AIDecisionLogRepository decisionRepo;
    private final BiasReportRepository biasRepo;

    public AIGovernanceService(AIModelRepository modelRepo, AIDecisionLogRepository decisionRepo,
                               BiasReportRepository biasRepo) {
        this.modelRepo = modelRepo;
        this.decisionRepo = decisionRepo;
        this.biasRepo = biasRepo;
    }

    /** Register a new AI model */
    public AIModel registerModel(AIModel model) {
        model.setModelId(model.getModelId() != null ? model.getModelId() : "MDL-" + UUID.randomUUID().toString().substring(0, 8));
        model.setStatus("REGISTERED");
        model.setCreatedAt(LocalDateTime.now().toString());
        return modelRepo.save(model);
    }

    /** Log an AI decision */
    public AIDecisionLog logDecision(String modelId, String input, String output, double confidence, String explanation, String riskImpact, int dataSubjects) {
        AIDecisionLog log = new AIDecisionLog();
        log.setDecisionId("DEC-" + UUID.randomUUID().toString().substring(0, 8));
        log.setModelId(modelId);
        log.setInputSummary(input);
        log.setOutputSummary(output);
        log.setConfidence(confidence);
        log.setExplanation(explanation);
        log.setRiskImpact(riskImpact);
        log.setDataSubjects(dataSubjects);
        log.setDecisionAt(LocalDateTime.now().toString());
        return decisionRepo.save(log);
    }

    /** Detect bias in model decisions */
    public BiasReport detectBias(String modelId, String biasType, String affectedGroup, double disparityScore) {
        String severity = disparityScore > 0.3 ? "HIGH" : disparityScore > 0.1 ? "MEDIUM" : "LOW";
        String remediation = severity.equals("HIGH") ? "Immediate model retraining required"
                : severity.equals("MEDIUM") ? "Monitor and retrain within 30 days" : "No action needed";

        BiasReport report = new BiasReport();
        report.setReportId("BIAS-" + UUID.randomUUID().toString().substring(0, 8));
        report.setModelId(modelId);
        report.setBiasType(biasType);
        report.setAffectedGroup(affectedGroup);
        report.setDisparityScore(disparityScore);
        report.setSeverity(severity);
        report.setRemediation(remediation);
        report.setStatus("DETECTED");
        report.setDetectedAt(LocalDateTime.now().toString());
        return biasRepo.save(report);
    }

    /** Explain a specific decision */
    public Map<String, Object> explainDecision(String decisionId) {
        Map<String, Object> result = new LinkedHashMap<>();
        decisionRepo.findAll().stream().filter(d -> d.getDecisionId().equals(decisionId)).findFirst().ifPresent(d -> {
            result.put("decisionId", d.getDecisionId());
            result.put("modelId", d.getModelId());
            result.put("input", d.getInputSummary());
            result.put("output", d.getOutputSummary());
            result.put("confidence", d.getConfidence());
            result.put("explanation", d.getExplanation());
            result.put("riskImpact", d.getRiskImpact());
            result.put("dataSubjectsAffected", d.getDataSubjects());
            result.put("decisionAt", d.getDecisionAt());
            // Include any bias reports for this model
            modelRepo.findByModelId(d.getModelId()).ifPresent(m -> {
                result.put("modelRiskLevel", m.getRiskLevel());
                result.put("modelAccuracy", m.getAccuracy());
            });
            result.put("biasReports", biasRepo.findByModelId(d.getModelId()).size());
        });
        return result;
    }

    /** Audit all decisions for a model */
    public Map<String, Object> auditModel(String modelId) {
        Map<String, Object> audit = new LinkedHashMap<>();
        modelRepo.findByModelId(modelId).ifPresent(m -> {
            audit.put("model", m);
            audit.put("totalDecisions", decisionRepo.findByModelId(modelId).size());
            audit.put("biasReports", biasRepo.findByModelId(modelId));
            audit.put("auditedAt", LocalDateTime.now().toString());
        });
        return audit;
    }

    public List<AIModel> getAllModels() { return modelRepo.findAll(); }
    public List<AIDecisionLog> getDecisions(String modelId) { return decisionRepo.findByModelId(modelId); }
    public List<BiasReport> getBiasReports(String modelId) { return biasRepo.findByModelId(modelId); }

    public Map<String, Object> getStats() {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("totalModels", modelRepo.count());
        s.put("totalDecisions", decisionRepo.count());
        s.put("totalBiasReports", biasRepo.count());
        s.put("highRiskModels", modelRepo.findByRiskLevel("HIGH").size());
        return s;
    }
}
