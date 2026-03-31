package com.ucm.service;

import com.ucm.model.ConsentArtifact;
import com.ucm.repository.ConsentArtifactRepository;
import com.ucm.repository.ConsentRecordRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ConsentArtifactService {

    private final ConsentArtifactRepository artifactRepo;
    private final ConsentRecordRepository consentRepo;

    public ConsentArtifactService(ConsentArtifactRepository artifactRepo,
                                  ConsentRecordRepository consentRepo) {
        this.artifactRepo = artifactRepo;
        this.consentRepo = consentRepo;
    }

    /**
     * Generates an immutable, hash-chained consent artifact for a consent record.
     */
    public ConsentArtifact generateArtifact(String consentId, String sectorCode,
                                             String purposeCode, String consentText,
                                             String language, String captureMode,
                                             String deviceInfo, String channel) {
        ConsentArtifact artifact = new ConsentArtifact();
        artifact.setArtifactId(UUID.randomUUID().toString());
        artifact.setConsentId(consentId);
        artifact.setSectorCode(sectorCode);
        artifact.setPurposeCode(purposeCode);
        artifact.setConsentText(consentText);
        artifact.setLanguage(language);
        artifact.setCaptureMode(captureMode);
        artifact.setDeviceInfo(deviceInfo);
        artifact.setChannel(channel);
        artifact.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        artifact.setVersion(1);

        // Build hash chain
        String previousHash = artifactRepo.findTopByOrderByIdDesc()
                .map(ConsentArtifact::getHash)
                .orElse("GENESIS");
        artifact.setPreviousHash(previousHash);

        String payload = artifact.getArtifactId() + "|" + consentId + "|" + sectorCode + "|"
                + purposeCode + "|" + consentText + "|" + language + "|"
                + artifact.getTimestamp() + "|" + previousHash;
        artifact.setHash(sha256(payload));

        // Get data categories from consent record
        consentRepo.findByConsentId(consentId).ifPresent(record ->
                artifact.setDataCategories(record.getDataCategories()));

        return artifactRepo.save(artifact);
    }

    public List<ConsentArtifact> getByConsentId(String consentId) {
        return artifactRepo.findByConsentId(consentId);
    }

    public Optional<ConsentArtifact> getByArtifactId(String artifactId) {
        return artifactRepo.findByArtifactId(artifactId);
    }

    /**
     * Validates integrity of a specific artifact by recomputing its hash.
     */
    public boolean validateArtifact(String artifactId) {
        return artifactRepo.findByArtifactId(artifactId).map(artifact -> {
            String payload = artifact.getArtifactId() + "|" + artifact.getConsentId() + "|"
                    + artifact.getSectorCode() + "|" + artifact.getPurposeCode() + "|"
                    + artifact.getConsentText() + "|" + artifact.getLanguage() + "|"
                    + artifact.getTimestamp() + "|" + artifact.getPreviousHash();
            return sha256(payload).equals(artifact.getHash());
        }).orElse(false);
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
