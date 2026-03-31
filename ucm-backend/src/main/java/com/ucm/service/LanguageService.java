package com.ucm.service;

import com.ucm.model.Language;
import com.ucm.repository.LanguageRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LanguageService {

    private final LanguageRepository languageRepo;

    // Offline translation stubs — in production, these map to offline NMT models
    private static final Map<String, Map<String, String>> COMMON_PHRASES = new HashMap<>();

    static {
        // Consent-specific phrases in multiple languages
        Map<String, String> hiTranslations = Map.of(
                "I consent to the processing of my personal data", "मैं अपने व्यक्तिगत डेटा के प्रसंस्करण के लिए सहमति देता/देती हूँ",
                "I withdraw my consent", "मैं अपनी सहमति वापस लेता/लेती हूँ",
                "Data processing purpose", "डेटा प्रसंस्करण का उद्देश्य",
                "Consent granted", "सहमति प्रदान की गई",
                "Consent revoked", "सहमति वापस ली गई"
        );
        COMMON_PHRASES.put("hi", hiTranslations);

        Map<String, String> bnTranslations = Map.of(
                "I consent to the processing of my personal data", "আমি আমার ব্যক্তিগত তথ্য প্রক্রিয়াকরণে সম্মতি দিচ্ছি",
                "I withdraw my consent", "আমি আমার সম্মতি প্রত্যাহার করছি",
                "Data processing purpose", "তথ্য প্রক্রিয়াকরণের উদ্দেশ্য",
                "Consent granted", "সম্মতি প্রদান করা হয়েছে",
                "Consent revoked", "সম্মতি প্রত্যাহার করা হয়েছে"
        );
        COMMON_PHRASES.put("bn", bnTranslations);

        Map<String, String> taTranslations = Map.of(
                "I consent to the processing of my personal data", "எனது தனிப்பட்ட தரவை செயலாக்க நான் சம்மதிக்கிறேன்",
                "I withdraw my consent", "நான் எனது சம்மதத்தை திரும்பப் பெறுகிறேன்",
                "Consent granted", "சம்மதம் வழங்கப்பட்டது",
                "Consent revoked", "சம்மதம் திரும்பப் பெறப்பட்டது"
        );
        COMMON_PHRASES.put("ta", taTranslations);

        Map<String, String> teTranslations = Map.of(
                "I consent to the processing of my personal data", "నా వ్యక్తిగత డేటా ప్రాసెసింగ్‌కు నేను సమ్మతిస్తున్నాను",
                "I withdraw my consent", "నేను నా సమ్మతిని ఉపసంహరిస్తున్నాను",
                "Consent granted", "సమ్మతి మంజూరు చేయబడింది",
                "Consent revoked", "సమ్మతి ఉపసంహరించబడింది"
        );
        COMMON_PHRASES.put("te", teTranslations);
    }

    public LanguageService(LanguageRepository languageRepo) {
        this.languageRepo = languageRepo;
    }

    public List<Language> getAllActiveLanguages() {
        return languageRepo.findByActive(1);
    }

    public Optional<Language> getByCode(String code) {
        return languageRepo.findByCode(code);
    }

    /**
     * Translate a phrase to the target language.
     * Uses cached common phrases first, then falls back to offline NMT models.
     */
    public String translate(String text, String sourceLanguage, String targetLanguage) {
        if (sourceLanguage.equals(targetLanguage)) return text;

        // Check common phrases cache
        Map<String, String> translations = COMMON_PHRASES.get(targetLanguage);
        if (translations != null && translations.containsKey(text)) {
            return translations.get(text);
        }

        // In production, this calls offline NMT model (e.g., IndicTrans, AI4Bharat)
        return text + " [" + targetLanguage + " translation pending — offline NMT model required]";
    }

    /**
     * Detect language from text using character set analysis.
     * Works offline — no API calls needed.
     */
    public Map<String, Object> detectLanguage(String text) {
        Map<String, Object> result = new LinkedHashMap<>();

        if (text == null || text.trim().isEmpty()) {
            result.put("language", "en");
            result.put("confidence", 0.0);
            return result;
        }

        // Unicode block-based language detection
        Map<String, Integer> scriptCounts = new LinkedHashMap<>();
        for (char c : text.toCharArray()) {
            Character.UnicodeBlock block = Character.UnicodeBlock.of(c);
            if (block == Character.UnicodeBlock.DEVANAGARI) {
                scriptCounts.merge("hi", 1, Integer::sum); // Could be Hindi, Marathi, etc.
            } else if (block == Character.UnicodeBlock.BENGALI) {
                scriptCounts.merge("bn", 1, Integer::sum);
            } else if (block == Character.UnicodeBlock.TAMIL) {
                scriptCounts.merge("ta", 1, Integer::sum);
            } else if (block == Character.UnicodeBlock.TELUGU) {
                scriptCounts.merge("te", 1, Integer::sum);
            } else if (block == Character.UnicodeBlock.GUJARATI) {
                scriptCounts.merge("gu", 1, Integer::sum);
            } else if (block == Character.UnicodeBlock.KANNADA) {
                scriptCounts.merge("kn", 1, Integer::sum);
            } else if (block == Character.UnicodeBlock.MALAYALAM) {
                scriptCounts.merge("ml", 1, Integer::sum);
            } else if (block == Character.UnicodeBlock.GURMUKHI) {
                scriptCounts.merge("pa", 1, Integer::sum);
            } else if (block == Character.UnicodeBlock.ORIYA) {
                scriptCounts.merge("or", 1, Integer::sum);
            } else if (block == Character.UnicodeBlock.ARABIC) {
                scriptCounts.merge("ur", 1, Integer::sum);
            } else if (block == Character.UnicodeBlock.BASIC_LATIN) {
                scriptCounts.merge("en", 1, Integer::sum);
            }
        }

        if (scriptCounts.isEmpty()) {
            result.put("language", "en");
            result.put("confidence", 0.5);
        } else {
            String detected = scriptCounts.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("en");
            int total = scriptCounts.values().stream().mapToInt(Integer::intValue).sum();
            double confidence = (double) scriptCounts.getOrDefault(detected, 0) / total;

            result.put("language", detected);
            result.put("confidence", Math.round(confidence * 100.0) / 100.0);
        }

        result.put("allDetected", scriptCounts);
        return result;
    }
}
