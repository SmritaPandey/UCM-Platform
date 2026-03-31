package com.ucm.service;

import com.ucm.model.PrivacyOperation;
import com.ucm.repository.PrivacyOperationRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Differential Privacy Service
 * Adds calibrated noise to analytics outputs to protect individual data.
 * Supports Laplace and Gaussian mechanisms with privacy budget tracking.
 */
@Service
public class DifferentialPrivacyService {

    private final PrivacyOperationRepository opRepo;
    private final Random random = new Random();

    public DifferentialPrivacyService(PrivacyOperationRepository opRepo) { this.opRepo = opRepo; }

    /** Apply Laplace noise to a numeric value */
    public Map<String, Object> applyLaplaceNoise(double trueValue, double epsilon, double sensitivity) {
        double b = sensitivity / epsilon; // Laplace scale
        double noise = laplaceSample(b);
        double noisyValue = trueValue + noise;

        PrivacyOperation op = logOperation("DIFFERENTIAL_PRIVACY", epsilon, "LAPLACE",
                "True value: " + trueValue, "Noisy value: " + noisyValue);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("originalValue", trueValue);
        result.put("noisyValue", Math.round(noisyValue * 100.0) / 100.0);
        result.put("epsilon", epsilon);
        result.put("mechanism", "LAPLACE");
        result.put("sensitivity", sensitivity);
        result.put("operationId", op.getOperationId());
        return result;
    }

    /** Apply Gaussian noise to a numeric value */
    public Map<String, Object> applyGaussianNoise(double trueValue, double epsilon, double delta, double sensitivity) {
        double sigma = sensitivity * Math.sqrt(2 * Math.log(1.25 / delta)) / epsilon;
        double noise = random.nextGaussian() * sigma;
        double noisyValue = trueValue + noise;

        PrivacyOperation op = logOperation("DIFFERENTIAL_PRIVACY", epsilon, "GAUSSIAN",
                "True value: " + trueValue, "Noisy value: " + noisyValue);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("originalValue", trueValue);
        result.put("noisyValue", Math.round(noisyValue * 100.0) / 100.0);
        result.put("epsilon", epsilon);
        result.put("delta", delta);
        result.put("mechanism", "GAUSSIAN");
        result.put("operationId", op.getOperationId());
        return result;
    }

    /** Anonymize a dataset (add noise to all values) */
    public Map<String, Object> anonymizeDataset(List<Double> values, double epsilon) {
        double sensitivity = 1.0;
        List<Double> anonymized = values.stream()
                .map(v -> v + laplaceSample(sensitivity / epsilon))
                .map(v -> Math.round(v * 100.0) / 100.0)
                .toList();

        logOperation("DIFFERENTIAL_PRIVACY", epsilon, "LAPLACE",
                "Dataset size: " + values.size(), "Anonymized dataset size: " + anonymized.size());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("originalSize", values.size());
        result.put("anonymizedValues", anonymized);
        result.put("epsilon", epsilon);
        result.put("privacyGuarantee", epsilon < 1.0 ? "STRONG" : epsilon < 5.0 ? "MODERATE" : "WEAK");
        return result;
    }

    private double laplaceSample(double scale) {
        double u = random.nextDouble() - 0.5;
        return -scale * Math.signum(u) * Math.log(1 - 2 * Math.abs(u));
    }

    private PrivacyOperation logOperation(String type, double epsilon, String noiseType, String input, String output) {
        PrivacyOperation op = new PrivacyOperation();
        op.setOperationId("PET-" + UUID.randomUUID().toString().substring(0, 8));
        op.setOperationType(type);
        op.setEpsilon(epsilon);
        op.setNoiseType(noiseType);
        op.setInputSummary(input);
        op.setOutputSummary(output);
        op.setPrivacyBudget(epsilon);
        op.setStatus("COMPLETED");
        op.setCreatedAt(LocalDateTime.now().toString());
        return opRepo.save(op);
    }

    public List<PrivacyOperation> getOperations() { return opRepo.findByOperationType("DIFFERENTIAL_PRIVACY"); }
    public Map<String, Object> getStats() {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("totalOperations", opRepo.count());
        s.put("dpOperations", opRepo.findByOperationType("DIFFERENTIAL_PRIVACY").size());
        return s;
    }
}
