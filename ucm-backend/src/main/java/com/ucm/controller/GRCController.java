package com.ucm.controller;

import com.ucm.model.RiskRegister;
import com.ucm.service.GRCService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/grc")
@CrossOrigin(origins = "*")
public class GRCController {

    private final GRCService service;

    public GRCController(GRCService service) {
        this.service = service;
    }

    // --- Risk Register ---
    @GetMapping("/risks")
    public ResponseEntity<List<RiskRegister>> getAllRisks() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/risks/{riskId}")
    public ResponseEntity<RiskRegister> getRisk(@PathVariable String riskId) {
        return service.getByRiskId(riskId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/risks/sector/{sectorCode}")
    public ResponseEntity<List<RiskRegister>> getRisksBySector(@PathVariable String sectorCode) {
        return ResponseEntity.ok(service.getBySector(sectorCode));
    }

    @GetMapping("/risks/level/{level}")
    public ResponseEntity<List<RiskRegister>> getRisksByLevel(@PathVariable String level) {
        return ResponseEntity.ok(service.getByLevel(level));
    }

    @PostMapping("/risks")
    public ResponseEntity<RiskRegister> createRisk(@RequestBody RiskRegister risk) {
        return ResponseEntity.ok(service.create(risk));
    }

    @PutMapping("/risks/{riskId}")
    public ResponseEntity<RiskRegister> updateRisk(@PathVariable String riskId, @RequestBody RiskRegister updates) {
        return ResponseEntity.ok(service.update(riskId, updates));
    }

    // --- Heatmap ---
    @GetMapping("/heatmap")
    public ResponseEntity<Map<String, Object>> getHeatmap(@RequestParam(required = false) String sector) {
        return ResponseEntity.ok(service.getHeatmap(sector));
    }

    // --- Stats ---
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(service.getStats());
    }

    // --- AI Chatbot (Compliance Assistant) ---
    @PostMapping("/chatbot")
    public ResponseEntity<Map<String, Object>> chatbot(@RequestBody Map<String, String> body) {
        String query = body.getOrDefault("query", "").toLowerCase();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("query", body.get("query"));

        // RAG-style knowledge base responses covering DPDP Act
        if (query.contains("consent")) {
            response.put("answer", "Under DPDP Act Section 6, consent must be free, specific, informed, unconditional, and unambiguous. "
                + "Key requirements:\n\n"
                + "1. Consent must be obtained BEFORE processing personal data\n"
                + "2. Each purpose requires separate consent\n"
                + "3. Pre-ticked boxes are prohibited\n"
                + "4. Consent withdrawal must be as easy as giving consent\n"
                + "5. Data Principal can withdraw consent at any time\n\n"
                + "Penalty: Up to ₹250 Crore per violation.\n\n"
                + "ISO Reference: ISO 27701:7.2.3\n"
                + "GDPR Equivalent: Article 7");
            response.put("sections", List.of("Section 6", "Section 6(2)", "Section 6(3)"));
        } else if (query.contains("breach") || query.contains("incident")) {
            response.put("answer", "Under DPDP Act Section 8(6), breach notification requirements:\n\n"
                + "1. Notify DPDP Board within 72 hours of discovery\n"
                + "2. Notify affected Data Principals without undue delay\n"
                + "3. Include: nature of breach, data affected, remedial measures\n"
                + "4. Maintain breach register\n"
                + "5. Conduct root cause analysis within 7 days\n\n"
                + "Penalty: Up to ₹250 Crore.\n\n"
                + "ISO Reference: ISO 27701:6.13.1\n"
                + "GDPR Equivalent: Articles 33-34");
            response.put("sections", List.of("Section 8(6)"));
        } else if (query.contains("child") || query.contains("minor")) {
            response.put("answer", "Under DPDP Act Section 9, child data protections:\n\n"
                + "1. Verifiable parental/guardian consent required for processing data of persons under 18\n"
                + "2. No behavioral tracking or monitoring of children\n"
                + "3. No targeted advertising directed at children\n"
                + "4. Processing must not cause harm to the child\n"
                + "5. Government may define exemptions for specific age groups\n\n"
                + "Penalty: Up to ₹250 Crore + possible criminal liability.\n\n"
                + "ISO Reference: ISO 27701:7.4.5\n"
                + "GDPR Equivalent: Article 8");
            response.put("sections", List.of("Section 9"));
        } else if (query.contains("right") || query.contains("access") || query.contains("erasure")) {
            response.put("answer", "Under DPDP Act Section 11, Data Principal Rights:\n\n"
                + "1. Right of Access — summary of data processed and processing activities\n"
                + "2. Right of Correction — correct inaccurate data\n"
                + "3. Right of Erasure — request deletion upon consent withdrawal\n"
                + "4. Right to Grievance — file complaints with DPO\n"
                + "5. Right to Nominate — appoint nominee for rights exercise\n\n"
                + "SLA: Acknowledgment within 48 hours, fulfillment within 30 days.\n\n"
                + "ISO Reference: ISO 27701:7.3.5\n"
                + "GDPR Equivalent: Articles 15-22");
            response.put("sections", List.of("Section 11", "Section 11(1)", "Section 11(2)"));
        } else if (query.contains("dpo") || query.contains("officer")) {
            response.put("answer", "Under DPDP Act Section 8(1) & Section 10:\n\n"
                + "Significant Data Fiduciaries must:\n"
                + "1. Appoint a Data Protection Officer (DPO) based in India\n"
                + "2. DPO represents the Fiduciary and is point of contact\n"
                + "3. DPO handles grievance redressal\n"
                + "4. DPO contact details must be published\n\n"
                + "Significant Data Fiduciary criteria (Section 10):\n"
                + "- Volume of data processed\n"
                + "- Risk to rights of Data Principal\n"
                + "- National security impact\n"
                + "- Processing of sensitive data");
            response.put("sections", List.of("Section 8(1)", "Section 10"));
        } else if (query.contains("cross") || query.contains("transfer") || query.contains("border")) {
            response.put("answer", "Under DPDP Act Section 16, Cross-Border Transfer:\n\n"
                + "1. Transfer only to jurisdictions notified by Central Government\n"
                + "2. Some countries may be restricted/blacklisted\n"
                + "3. Government may impose additional conditions\n"
                + "4. Contractual safeguards required\n"
                + "5. Risk assessment mandatory per transfer\n\n"
                + "ISO Reference: ISO 27701:7.5.2\n"
                + "GDPR Equivalent: Chapter V (Articles 44-50)");
            response.put("sections", List.of("Section 16"));
        } else if (query.contains("penalty") || query.contains("fine") || query.contains("punishment")) {
            response.put("answer", "DPDP Act 2023 Penalty Framework:\n\n"
                + "1. General non-compliance: Up to ₹50 Crore\n"
                + "2. Failure to prevent data breach: Up to ₹250 Crore\n"
                + "3. Non-compliance with child data provisions: Up to ₹200 Crore\n"
                + "4. Failure to notify breach: Up to ₹200 Crore\n"
                + "5. Non-compliance with DPDP Board direction: Up to ₹50 Crore\n"
                + "6. Data Principal duties violation: Up to ₹10,000\n\n"
                + "Note: Penalties can be cumulative and are per violation basis.");
            response.put("sections", List.of("Section 33", "Schedule"));
        } else {
            response.put("answer", "I'm the UCCMP Compliance Assistant. I can help with:\n\n"
                + "• Consent requirements (Section 6)\n"
                + "• Privacy notice obligations (Section 5)\n"
                + "• Data breach notification (Section 8(6))\n"
                + "• Child data protection (Section 9)\n"
                + "• Data Principal rights (Section 11)\n"
                + "• Cross-border transfers (Section 16)\n"
                + "• Penalties and fines (Section 33)\n"
                + "• DPO appointment requirements\n"
                + "• Data retention and erasure\n\n"
                + "Ask me about any DPDP Act section or compliance requirement.");
            response.put("sections", List.of());
        }

        response.put("timestamp", LocalDateTime.now().toString());
        response.put("source", "UCCMP RAG Knowledge Base — DPDP Act 2023");
        return ResponseEntity.ok(response);
    }
}
