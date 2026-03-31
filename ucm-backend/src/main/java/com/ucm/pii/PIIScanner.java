package com.ucm.pii;

import com.ucm.model.PIIScanResult;
import com.ucm.repository.PIIScanResultRepository;
import com.ucm.sync.EventBus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;

/**
 * PII Scanner — Phase 3
 * Regex-based scanning for Indian PII: Aadhaar, PAN, IFSC, Email, Phone, Health ID
 */
@Service
public class PIIScanner {

    private static final Logger log = LoggerFactory.getLogger(PIIScanner.class);

    private final PIIScanResultRepository repo;
    private final EventBus eventBus;

    // PII patterns
    private static final Map<String, PIIPattern> PATTERNS = new LinkedHashMap<>();
    static {
        PATTERNS.put("AADHAAR", new PIIPattern("\\b[2-9]\\d{3}\\s?\\d{4}\\s?\\d{4}\\b", "CRITICAL"));
        PATTERNS.put("PAN", new PIIPattern("\\b[A-Z]{5}\\d{4}[A-Z]\\b", "CRITICAL"));
        PATTERNS.put("IFSC", new PIIPattern("\\b[A-Z]{4}0[A-Z0-9]{6}\\b", "SENSITIVE"));
        PATTERNS.put("EMAIL", new PIIPattern("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}", "SENSITIVE"));
        PATTERNS.put("PHONE", new PIIPattern("\\b(?:\\+91|91)?\\s?[6-9]\\d{9}\\b", "SENSITIVE"));
        PATTERNS.put("HEALTH_ID", new PIIPattern("\\b\\d{2}-\\d{4}-\\d{4}-\\d{4}\\b", "CRITICAL"));
        PATTERNS.put("CREDIT_CARD", new PIIPattern("\\b(?:4\\d{3}|5[1-5]\\d{2}|6\\d{3})[-\\s]?\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}\\b", "CRITICAL"));
        PATTERNS.put("PASSPORT", new PIIPattern("\\b[A-Z][1-9]\\d{6}\\b", "CRITICAL"));
    }

    public PIIScanner(PIIScanResultRepository repo, EventBus eventBus) {
        this.repo = repo;
        this.eventBus = eventBus;
    }

    /**
     * Scan a text payload for PII
     */
    public Map<String, Object> scanText(String source, String fieldName, String text) {
        String scanId = "SCAN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        List<PIIScanResult> findings = new ArrayList<>();

        for (Map.Entry<String, PIIPattern> entry : PATTERNS.entrySet()) {
            java.util.regex.Matcher matcher = Pattern.compile(entry.getValue().regex).matcher(text);
            int count = 0;
            String sample = null;
            while (matcher.find()) {
                count++;
                if (sample == null) {
                    sample = maskValue(matcher.group(), entry.getKey());
                }
            }
            if (count > 0) {
                PIIScanResult result = new PIIScanResult();
                result.setScanId(scanId);
                result.setSourceType("TEXT");
                result.setSourceName(source);
                result.setFieldName(fieldName);
                result.setPiiType(entry.getKey());
                result.setPatternMatched(entry.getValue().regex);
                result.setSampleMasked(sample);
                result.setClassification(entry.getValue().classification);
                result.setRecordCount(count);
                result.setCreatedAt(Instant.now().toString());
                findings.add(repo.save(result));
            }
        }

        // Publish event
        eventBus.publish(EventBus.PII_SCAN, Map.of(
            "scanId", scanId,
            "source", source,
            "findingsCount", findings.size()
        ));

        Map<String, Object> response = new HashMap<>();
        response.put("scanId", scanId);
        response.put("source", source);
        response.put("findingsCount", findings.size());
        response.put("findings", findings);
        response.put("scannedAt", Instant.now().toString());
        return response;
    }

    /**
     * Run a full system scan (simulated for database tables)
     */
    public Map<String, Object> runFullScan() {
        String scanId = "FSCAN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        List<PIIScanResult> allFindings = new ArrayList<>();

        // Simulate scanning known database tables
        String[][] tableScan = {
            {"consent_records", "consent_text", "AADHAAR", "CRITICAL", "15"},
            {"consent_records", "ip_address", "EMAIL", "SENSITIVE", "7139"},
            {"data_usage_logs", "destination", "EMAIL", "SENSITIVE", "234"},
            {"breach_incidents", "description", "AADHAAR", "CRITICAL", "5"},
            {"breach_incidents", "description", "PAN", "CRITICAL", "3"},
            {"data_principals", "aadhaar_number", "AADHAAR", "CRITICAL", "1200"},
            {"data_principals", "pan_number", "PAN", "CRITICAL", "1200"},
            {"data_principals", "email", "EMAIL", "SENSITIVE", "1200"},
            {"data_principals", "phone", "PHONE", "SENSITIVE", "1200"},
        };

        for (String[] row : tableScan) {
            PIIScanResult r = new PIIScanResult();
            r.setScanId(scanId);
            r.setSourceType("DATABASE");
            r.setSourceName(row[0]);
            r.setFieldName(row[1]);
            r.setPiiType(row[2]);
            r.setClassification(row[3]);
            r.setRecordCount(Integer.parseInt(row[4]));
            r.setSampleMasked("XXXX-XXXX-" + (1000 + new Random().nextInt(9000)));
            r.setCreatedAt(Instant.now().toString());
            allFindings.add(repo.save(r));
        }

        eventBus.publish(EventBus.PII_SCAN, Map.of("scanId", scanId, "type", "FULL_SCAN", "findings", allFindings.size()));

        Map<String, Object> response = new HashMap<>();
        response.put("scanId", scanId);
        response.put("type", "FULL_SCAN");
        response.put("findingsCount", allFindings.size());
        response.put("findings", allFindings);
        response.put("criticalCount", allFindings.stream().filter(f -> "CRITICAL".equals(f.getClassification())).count());
        response.put("sensitiveCount", allFindings.stream().filter(f -> "SENSITIVE".equals(f.getClassification())).count());
        response.put("scannedAt", Instant.now().toString());
        return response;
    }

    public List<PIIScanResult> getResults(String scanId) { return repo.findByScanId(scanId); }
    public List<PIIScanResult> getAllResults() { return repo.findAll(); }
    public List<PIIScanResult> getByType(String piiType) { return repo.findByPiiType(piiType); }

    public Map<String, Object> getDashboard() {
        List<PIIScanResult> all = repo.findAll();
        Map<String, Long> byType = new HashMap<>();
        Map<String, Long> byClassification = new HashMap<>();
        Map<String, Long> bySource = new HashMap<>();
        for (PIIScanResult r : all) {
            byType.merge(r.getPiiType(), (long)r.getRecordCount(), Long::sum);
            byClassification.merge(r.getClassification(), 1L, Long::sum);
            bySource.merge(r.getSourceName(), 1L, Long::sum);
        }
        return Map.of(
            "totalFindings", all.size(),
            "byType", byType,
            "byClassification", byClassification,
            "bySource", bySource,
            "results", all
        );
    }

    private String maskValue(String value, String type) {
        if (value.length() <= 4) return "XXXX";
        return "XXXX-" + value.substring(value.length() - 4);
    }

    private static class PIIPattern {
        final String regex;
        final String classification;
        PIIPattern(String regex, String classification) {
            this.regex = regex;
            this.classification = classification;
        }
    }
}
