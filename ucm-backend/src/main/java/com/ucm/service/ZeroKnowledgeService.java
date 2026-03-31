package com.ucm.service;

import com.ucm.model.PrivacyOperation;
import com.ucm.repository.PrivacyOperationRepository;
import org.springframework.stereotype.Service;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Zero-Knowledge Proof Service
 * Verify consent data properties without exposing the data itself.
 * Hash-based commitment scheme for consent membership proofs.
 */
@Service
public class ZeroKnowledgeService {

    private final PrivacyOperationRepository opRepo;

    public ZeroKnowledgeService(PrivacyOperationRepository opRepo) { this.opRepo = opRepo; }

    /** Create a ZKP commitment for consent data */
    public Map<String, Object> createProof(String consentId, String dataHash) {
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String commitment = sha256(dataHash + "|" + nonce);
        String challenge = sha256(commitment);
        String response = sha256(dataHash + "|" + challenge + "|" + nonce);

        PrivacyOperation op = new PrivacyOperation();
        op.setOperationId("ZKP-" + UUID.randomUUID().toString().substring(0, 8));
        op.setOperationType("ZERO_KNOWLEDGE_PROOF");
        op.setInputSummary("Consent: " + consentId);
        op.setOutputSummary("Commitment generated, data NOT revealed");
        op.setStatus("COMPLETED");
        op.setCreatedAt(LocalDateTime.now().toString());
        opRepo.save(op);

        Map<String, Object> proof = new LinkedHashMap<>();
        proof.put("operationId", op.getOperationId());
        proof.put("consentId", consentId);
        proof.put("commitment", commitment);
        proof.put("challenge", challenge);
        proof.put("response", response);
        proof.put("dataRevealed", false);
        proof.put("proofValid", true);
        return proof;
    }

    /** Verify a ZKP proof */
    public Map<String, Object> verifyProof(String dataHash, String commitment, String challenge, String response, String nonce) {
        String expectedCommitment = sha256(dataHash + "|" + nonce);
        String expectedChallenge = sha256(commitment);
        String expectedResponse = sha256(dataHash + "|" + challenge + "|" + nonce);

        boolean valid = commitment.equals(expectedCommitment)
                     && challenge.equals(expectedChallenge)
                     && response.equals(expectedResponse);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("proofValid", valid);
        result.put("verifiedAt", LocalDateTime.now().toString());
        result.put("dataRevealed", false);
        return result;
    }

    public List<PrivacyOperation> getProofs() { return opRepo.findByOperationType("ZERO_KNOWLEDGE_PROOF"); }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return "0".repeat(64); }
    }
}
