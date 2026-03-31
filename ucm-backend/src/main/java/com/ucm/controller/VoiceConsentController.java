package com.ucm.controller;

import com.ucm.service.VoiceConsentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class VoiceConsentController {

    private final VoiceConsentService voiceService;

    public VoiceConsentController(VoiceConsentService voiceService) {
        this.voiceService = voiceService;
    }

    /**
     * POST /consent/voice — Capture voice consent
     * Accepts audio file + consent ID + language
     */
    @PostMapping("/consent/voice")
    public ResponseEntity<Map<String, Object>> captureVoiceConsent(
            @RequestParam("audio") MultipartFile audioFile,
            @RequestParam(value = "consentId", required = false) String consentId,
            @RequestParam(value = "language", required = false) String language) throws IOException {
        return ResponseEntity.ok(voiceService.processVoiceConsent(consentId, audioFile, language));
    }

    /**
     * POST /consent/revoke/voice — Revoke consent via voice
     */
    @PostMapping("/consent/revoke/voice")
    public ResponseEntity<Map<String, Object>> revokeVoiceConsent(
            @RequestParam("audio") MultipartFile audioFile,
            @RequestParam("consentId") String consentId,
            @RequestParam(value = "language", required = false) String language) throws IOException {
        return ResponseEntity.ok(voiceService.processVoiceRevocation(consentId, audioFile, language));
    }

    /**
     * POST /voice/transcribe — Standalone speech-to-text
     */
    @PostMapping("/voice/transcribe")
    public ResponseEntity<Map<String, Object>> transcribe(
            @RequestParam("audio") MultipartFile audioFile,
            @RequestParam(value = "language", required = false) String language) throws IOException {
        return ResponseEntity.ok(voiceService.transcribeAudio(audioFile, language));
    }
}
