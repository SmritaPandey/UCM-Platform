package com.ucm.service;

import com.ucm.model.PrivacyOperation;
import com.ucm.repository.PrivacyOperationRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Federated Learning Service
 * Simulates federated learning — training AI models without exposing raw data.
 * Gradient aggregation and model weight management.
 */
@Service
public class FederatedLearningService {

    private final PrivacyOperationRepository opRepo;

    public FederatedLearningService(PrivacyOperationRepository opRepo) { this.opRepo = opRepo; }

    /** Simulate a federated learning round */
    public Map<String, Object> executeRound(int participants, String datasetId, String modelPurpose) {
        // Simulate gradient aggregation from multiple participants
        Random rng = new Random();
        List<Map<String, Double>> gradients = new ArrayList<>();
        for (int i = 0; i < participants; i++) {
            Map<String, Double> g = new LinkedHashMap<>();
            g.put("weight_update", rng.nextGaussian() * 0.01);
            g.put("loss", 0.5 + rng.nextDouble() * 0.3);
            g.put("accuracy", 0.7 + rng.nextDouble() * 0.25);
            gradients.add(g);
        }

        // Aggregate (FedAvg)
        double avgLoss = gradients.stream().mapToDouble(g -> g.get("loss")).average().orElse(0);
        double avgAccuracy = gradients.stream().mapToDouble(g -> g.get("accuracy")).average().orElse(0);

        PrivacyOperation op = new PrivacyOperation();
        op.setOperationId("FL-" + UUID.randomUUID().toString().substring(0, 8));
        op.setOperationType("FEDERATED_LEARNING");
        op.setDatasetId(datasetId);
        op.setParticipants(participants);
        op.setInputSummary("FedAvg round with " + participants + " participants, purpose: " + modelPurpose);
        op.setOutputSummary("Avg loss: " + String.format("%.4f", avgLoss) + ", Avg accuracy: " + String.format("%.2f%%", avgAccuracy * 100));
        op.setStatus("COMPLETED");
        op.setCreatedAt(LocalDateTime.now().toString());
        opRepo.save(op);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("operationId", op.getOperationId());
        result.put("participants", participants);
        result.put("aggregationMethod", "FedAvg");
        result.put("averageLoss", Math.round(avgLoss * 10000.0) / 10000.0);
        result.put("averageAccuracy", Math.round(avgAccuracy * 10000.0) / 10000.0);
        result.put("dataExposed", false);
        result.put("privacyPreserved", true);
        return result;
    }

    public List<PrivacyOperation> getRounds() { return opRepo.findByOperationType("FEDERATED_LEARNING"); }
}
