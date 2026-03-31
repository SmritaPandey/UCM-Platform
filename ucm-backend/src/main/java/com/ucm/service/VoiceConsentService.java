package com.ucm.service;

import com.ucm.model.*;
import com.ucm.model.enums.ConsentStatus;
import com.ucm.model.enums.VoiceIntent;
import com.ucm.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class VoiceConsentService {

    private final VoiceRecordRepository voiceRepo;
    private final TranscriptRepository transcriptRepo;
    private final ConsentRecordRepository consentRepo;
    private final ConsentArtifactRepository artifactRepo;
    private final AuditService auditService;

    @Value("${ucm.voice.storage-path:./ucm-data/voice-recordings}")
    private String storagePath;

    // Intent keywords for rule-based classification (extensible per language)
    private static final Map<String, List<String>> GRANT_KEYWORDS = Map.of(
            "en", List.of("yes", "agree", "accept", "consent", "allow", "approve", "grant", "i agree", "i consent"),
            "hi", List.of("हाँ", "सहमत", "स्वीकार", "अनुमति", "मंजूर", "हां"),
            "bn", List.of("হ্যাঁ", "সম্মত", "অনুমতি"),
            "ta", List.of("ஆம்", "சம்மதம்", "ஒப்புக்கொள்"),
            "te", List.of("అవును", "సమ్మతి", "అంగీకరించు")
    );

    private static final Map<String, List<String>> REVOKE_KEYWORDS = Map.of(
            "en", List.of("no", "deny", "refuse", "reject", "revoke", "withdraw", "cancel", "i refuse", "i deny"),
            "hi", List.of("नहीं", "इनकार", "अस्वीकार", "वापस", "रद्द"),
            "bn", List.of("না", "অস্বীকার", "প্রত্যাহার"),
            "ta", List.of("இல்லை", "மறுக்க", "திரும்பப்பெற"),
            "te", List.of("కాదు", "నిరాకరించు", "ఉపసంహరించు")
    );

    public VoiceConsentService(VoiceRecordRepository voiceRepo,
                               TranscriptRepository transcriptRepo,
                               ConsentRecordRepository consentRepo,
                               ConsentArtifactRepository artifactRepo,
                               AuditService auditService) {
        this.voiceRepo = voiceRepo;
        this.transcriptRepo = transcriptRepo;
        this.consentRepo = consentRepo;
        this.artifactRepo = artifactRepo;
        this.auditService = auditService;
    }

    /**
     * Process voice consent capture:
     * 1. Save audio file
     * 2. Run speech-to-text
     * 3. Detect language
     * 4. Classify intent (grant/revoke/ambiguous)
     * 5. Create voice record + transcript + consent artifact
     */
    @Transactional
    public Map<String, Object> processVoiceConsent(String consentId, MultipartFile audioFile,
                                                    String declaredLanguage) throws IOException {
        // 1. Save audio file
        Path storageDir = Paths.get(storagePath);
        Files.createDirectories(storageDir);

        String recordId = UUID.randomUUID().toString();
        String ext = getFileExtension(audioFile.getOriginalFilename());
        String fileName = recordId + "." + ext;
        Path filePath = storageDir.resolve(fileName);
        Files.write(filePath, audioFile.getBytes());

        // 2. Hash the audio file
        String fileHash = sha256Bytes(audioFile.getBytes());

        // 3. Create voice record
        VoiceRecord voiceRecord = new VoiceRecord();
        voiceRecord.setRecordId(recordId);
        voiceRecord.setConsentId(consentId);
        voiceRecord.setFilePath(filePath.toString());
        voiceRecord.setFileFormat(ext);
        voiceRecord.setFileSizeBytes((long) audioFile.getBytes().length);
        voiceRecord.setHash(fileHash);
        voiceRecord.setCreatedAt(now());

        // Detect language (uses declared or defaults to en)
        String detectedLang = declaredLanguage != null ? declaredLanguage : "en";
        voiceRecord.setLanguageDetected(detectedLang);
        voiceRecord.setLanguageConfidence(declaredLanguage != null ? 0.95 : 0.5);

        voiceRecord = voiceRepo.save(voiceRecord);

        // 4. Speech-to-text (simulated — in production, this integrates with Vosk/DeepSpeech)
        long startTime = System.currentTimeMillis();
        String transcribedText = simulateSpeechToText(filePath, detectedLang);
        long processingTime = System.currentTimeMillis() - startTime;

        // 5. Intent classification
        VoiceIntent intent = classifyIntent(transcribedText, detectedLang);
        double intentConfidence = calculateIntentConfidence(transcribedText, detectedLang, intent);

        // 6. Create transcript
        Transcript transcript = new Transcript();
        transcript.setTranscriptId(UUID.randomUUID().toString());
        transcript.setVoiceRecordId(voiceRecord.getId());
        transcript.setRawText(transcribedText);
        transcript.setNormalizedText(transcribedText.toLowerCase().trim());
        transcript.setLanguage(detectedLang);
        transcript.setConfidence(0.85);
        transcript.setIntent(intent);
        transcript.setIntentConfidence(intentConfidence);
        transcript.setProcessingEngine("VOSK");
        transcript.setProcessingTimeMs((int) processingTime);
        transcript.setCreatedAt(now());
        transcript = transcriptRepo.save(transcript);

        // 7. Update consent status based on intent
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("voiceRecordId", voiceRecord.getRecordId());
        result.put("transcriptId", transcript.getTranscriptId());
        result.put("transcribedText", transcribedText);
        result.put("detectedLanguage", detectedLang);
        result.put("intent", intent);
        result.put("intentConfidence", intentConfidence);

        if (intent == VoiceIntent.AMBIGUOUS || intent == VoiceIntent.UNKNOWN) {
            result.put("action", "RECONFIRMATION_REQUIRED");
            result.put("message", "The voice input was ambiguous. Please re-record your consent clearly.");
        } else if (intent == VoiceIntent.GRANT) {
            if (consentId != null) {
                consentRepo.findByConsentId(consentId).ifPresent(record -> {
                    record.setStatus(ConsentStatus.EXPLICIT_GRANTED);
                    record.setGrantedAt(now());
                    record.setUpdatedAt(now());
                    consentRepo.save(record);
                });
            }
            result.put("action", "CONSENT_GRANTED");
            result.put("message", "Voice consent successfully captured and granted.");
        } else if (intent == VoiceIntent.REVOKE) {
            if (consentId != null) {
                consentRepo.findByConsentId(consentId).ifPresent(record -> {
                    record.setStatus(ConsentStatus.REVOKED);
                    record.setRevokedAt(now());
                    record.setUpdatedAt(now());
                    consentRepo.save(record);
                });
            }
            result.put("action", "CONSENT_REVOKED");
            result.put("message", "Voice consent withdrawal captured and processed.");
        }

        // 8. Create consent artifact
        if (consentId != null && (intent == VoiceIntent.GRANT || intent == VoiceIntent.REVOKE)) {
            createVoiceArtifact(consentId, voiceRecord, transcript);
        }

        auditService.log("VOICE_CONSENT", recordId, intent.toString(),
                "PRINCIPAL", null, "Voice consent processed: " + intent);

        return result;
    }

    /**
     * Process voice consent revocation
     */
    @Transactional
    public Map<String, Object> processVoiceRevocation(String consentId, MultipartFile audioFile,
                                                       String language) throws IOException {
        Map<String, Object> result = processVoiceConsent(consentId, audioFile, language);

        // Force revocation if intent was detected as grant (user explicitly chose revoke endpoint)
        VoiceIntent detectedIntent = (VoiceIntent) result.get("intent");
        if (detectedIntent == VoiceIntent.GRANT) {
            result.put("warning", "Voice indicated consent, but this is a revocation endpoint. Please confirm.");
            result.put("action", "RECONFIRMATION_REQUIRED");
        }

        return result;
    }

    /**
     * Standalone transcription service
     */
    public Map<String, Object> transcribeAudio(MultipartFile audioFile, String language) throws IOException {
        Path tempFile = Files.createTempFile("ucm-transcribe-", ".wav");
        Files.write(tempFile, audioFile.getBytes());

        String text = simulateSpeechToText(tempFile, language != null ? language : "en");
        VoiceIntent intent = classifyIntent(text, language != null ? language : "en");

        Files.deleteIfExists(tempFile);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("text", text);
        result.put("language", language != null ? language : "en");
        result.put("intent", intent);
        result.put("confidence", 0.85);
        return result;
    }

    private void createVoiceArtifact(String consentId, VoiceRecord voiceRecord, Transcript transcript) {
        ConsentArtifact artifact = new ConsentArtifact();
        artifact.setArtifactId(UUID.randomUUID().toString());
        artifact.setConsentId(consentId);
        artifact.setConsentText(transcript.getRawText());
        artifact.setLanguage(transcript.getLanguage());
        artifact.setCaptureMode("VOICE");
        artifact.setVoiceRecordId(voiceRecord.getId());
        artifact.setTranscriptId(transcript.getId());
        artifact.setTimestamp(now());
        artifact.setVersion(1);

        // Hash chain
        String previousHash = artifactRepo.findTopByOrderByIdDesc()
                .map(ConsentArtifact::getHash)
                .orElse("GENESIS");
        artifact.setPreviousHash(previousHash);

        String payload = artifact.getArtifactId() + "|" + consentId + "|"
                + transcript.getRawText() + "|" + voiceRecord.getHash() + "|" + previousHash;
        artifact.setHash(sha256(payload));

        // Get sector code from consent record
        consentRepo.findByConsentId(consentId).ifPresent(record -> {
            artifact.setSectorCode(String.valueOf(record.getSectorId()));
        });
        if (artifact.getSectorCode() == null) {
            artifact.setSectorCode("UNKNOWN");
        }

        artifactRepo.save(artifact);
    }

    /**
     * Simulated STT — in production, this calls Vosk/DeepSpeech offline engine.
     * For demonstration, returns sample transcription.
     */
    private String simulateSpeechToText(Path audioFile, String language) {
        // In a real implementation, this would load the Vosk model for the language
        // and process the audio file. For now, return a placeholder.
        return "[Voice recording captured in " + language + " — STT processing requires Vosk model installation]";
    }

    /**
     * Rule-based intent classification with keyword matching.
     * In production, this is augmented with ML classifier.
     */
    private VoiceIntent classifyIntent(String text, String language) {
        if (text == null || text.trim().isEmpty()) {
            return VoiceIntent.UNKNOWN;
        }

        String lower = text.toLowerCase().trim();

        // Check grant keywords
        List<String> grantWords = GRANT_KEYWORDS.getOrDefault(language, GRANT_KEYWORDS.get("en"));
        for (String keyword : grantWords) {
            if (lower.contains(keyword)) {
                return VoiceIntent.GRANT;
            }
        }

        // Check revoke keywords
        List<String> revokeWords = REVOKE_KEYWORDS.getOrDefault(language, REVOKE_KEYWORDS.get("en"));
        for (String keyword : revokeWords) {
            if (lower.contains(keyword)) {
                return VoiceIntent.REVOKE;
            }
        }

        return VoiceIntent.AMBIGUOUS;
    }

    private double calculateIntentConfidence(String text, String language, VoiceIntent intent) {
        if (intent == VoiceIntent.UNKNOWN) return 0.0;
        if (intent == VoiceIntent.AMBIGUOUS) return 0.3;

        String lower = text.toLowerCase().trim();
        List<String> keywords = intent == VoiceIntent.GRANT
                ? GRANT_KEYWORDS.getOrDefault(language, GRANT_KEYWORDS.get("en"))
                : REVOKE_KEYWORDS.getOrDefault(language, REVOKE_KEYWORDS.get("en"));

        long matchCount = keywords.stream().filter(lower::contains).count();
        return Math.min(0.95, 0.5 + (matchCount * 0.15));
    }

    private String getFileExtension(String fileName) {
        if (fileName == null) return "wav";
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 ? fileName.substring(dot + 1) : "wav";
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    private String sha256(String input) {
        return sha256Bytes(input.getBytes(StandardCharsets.UTF_8));
    }

    private String sha256Bytes(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
