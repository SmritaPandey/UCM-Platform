package com.ucm.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Universal Data Ingestion Service — Phase 2
 * Manages sector API adapters, schema mapping, field normalization,
 * and real-time data lineage tracking for the ingestion pipeline.
 */
@Service
public class DataIngestionService {

    // Pre-built sector adapter templates
    private static final Map<String, Map<String, Object>> SECTOR_ADAPTERS = new LinkedHashMap<>();

    static {
        // BFSI Adapters
        SECTOR_ADAPTERS.put("BFSI_CBS", Map.of(
            "name", "Core Banking System", "sector", "BFSI", "protocol", "REST/SOAP",
            "endpoints", List.of("/accounts", "/transactions", "/kyc", "/statements"),
            "piiFields", List.of("aadhaar", "pan", "account_number", "phone", "email"),
            "authType", "OAuth2 + mTLS", "dataFormat", "JSON/XML",
            "complianceReqs", List.of("RBI_KYC", "PMLA", "DPDP_S5")
        ));
        SECTOR_ADAPTERS.put("BFSI_UPI", Map.of(
            "name", "UPI Gateway (NPCI)", "sector", "BFSI", "protocol", "REST",
            "endpoints", List.of("/collect", "/pay", "/mandate", "/status"),
            "piiFields", List.of("vpa", "phone", "account_number"),
            "authType", "API Key + Digital Signature", "dataFormat", "JSON",
            "complianceReqs", List.of("NPCI_UPI_SPEC", "RBI_PSS")
        ));
        SECTOR_ADAPTERS.put("BFSI_KYC", Map.of(
            "name", "eKYC / CKYC Registry", "sector", "BFSI", "protocol", "REST/XML",
            "endpoints", List.of("/ekyc/verify", "/ckyc/search", "/ckyc/download"),
            "piiFields", List.of("aadhaar", "pan", "photo", "address", "dob"),
            "authType", "Digital Certificate + OTP", "dataFormat", "XML/JSON",
            "complianceReqs", List.of("RBI_KYC_ML", "UIDAI_EKYC", "DPDP_S4")
        ));
        SECTOR_ADAPTERS.put("BFSI_AML", Map.of(
            "name", "AML/CFT Screening", "sector", "BFSI", "protocol", "REST",
            "endpoints", List.of("/screen", "/watchlist", "/str/report"),
            "piiFields", List.of("name", "pan", "passport", "address"),
            "authType", "OAuth2", "dataFormat", "JSON",
            "complianceReqs", List.of("PMLA_2002", "FATF", "RBI_KYC_ML")
        ));

        // Healthcare Adapters
        SECTOR_ADAPTERS.put("HEALTH_EHR", Map.of(
            "name", "Electronic Health Records", "sector", "HEALTHCARE", "protocol", "FHIR/HL7",
            "endpoints", List.of("/patient", "/observation", "/condition", "/medication"),
            "piiFields", List.of("health_id", "aadhaar", "phone", "diagnosis", "prescription"),
            "authType", "OAuth2 + Consent Artifact", "dataFormat", "FHIR JSON",
            "complianceReqs", List.of("ABDM_NDHM", "DPDP_S7", "HIPAA_EQUIV")
        ));
        SECTOR_ADAPTERS.put("HEALTH_ABDM", Map.of(
            "name", "ABDM Health Stack", "sector", "HEALTHCARE", "protocol", "REST",
            "endpoints", List.of("/health-id/create", "/consent/request", "/health-info/fetch"),
            "piiFields", List.of("abha_number", "health_records", "lab_reports"),
            "authType", "ABDM Gateway Token", "dataFormat", "JSON",
            "complianceReqs", List.of("ABDM_SPEC", "DPDP_S4", "NMC_GUIDELINES")
        ));

        // Insurance Adapters
        SECTOR_ADAPTERS.put("INS_POLICY", Map.of(
            "name", "Insurance Policy Management", "sector", "INSURANCE", "protocol", "REST",
            "endpoints", List.of("/policy/create", "/policy/renew", "/policy/claim", "/tpa/authorize"),
            "piiFields", List.of("pan", "aadhaar", "health_records", "nominee_details"),
            "authType", "OAuth2 + API Key", "dataFormat", "JSON",
            "complianceReqs", List.of("IRDAI_GUIDELINES", "DPDP_S5", "IIB_SPEC")
        ));

        // Telecom Adapters
        SECTOR_ADAPTERS.put("TELCO_KYC", Map.of(
            "name", "Telecom KYC & CDR", "sector", "TELECOM", "protocol", "REST",
            "endpoints", List.of("/subscriber/kyc", "/cdr/query", "/usage/summary"),
            "piiFields", List.of("aadhaar", "phone", "imei", "location", "call_records"),
            "authType", "mTLS + API Key", "dataFormat", "JSON/CSV",
            "complianceReqs", List.of("TRAI_REGULATIONS", "DOT_LICENSE", "DPDP_S4")
        ));

        // E-Commerce
        SECTOR_ADAPTERS.put("ECOM_PLATFORM", Map.of(
            "name", "E-Commerce Platform", "sector", "E_COMMERCE", "protocol", "REST/GraphQL",
            "endpoints", List.of("/orders", "/customers", "/payments", "/reviews"),
            "piiFields", List.of("email", "phone", "address", "payment_info", "purchase_history"),
            "authType", "OAuth2", "dataFormat", "JSON",
            "complianceReqs", List.of("DPDP_S4", "DPDP_S5", "CPA_2019")
        ));

        // Government
        SECTOR_ADAPTERS.put("GOV_DIGILOCKER", Map.of(
            "name", "DigiLocker / Government DB", "sector", "GOVERNMENT", "protocol", "REST",
            "endpoints", List.of("/document/pull", "/document/verify", "/aadhaar/verify"),
            "piiFields", List.of("aadhaar", "pan", "voter_id", "passport", "driving_license"),
            "authType", "Digital Certificate + OTP", "dataFormat", "JSON/XML",
            "complianceReqs", List.of("IT_ACT_2000", "DPDP_S17", "UIDAI_ACT")
        ));

        // HRMS
        SECTOR_ADAPTERS.put("HRMS_SYSTEM", Map.of(
            "name", "HR Management System", "sector", "HRMS", "protocol", "REST",
            "endpoints", List.of("/employees", "/payroll", "/attendance", "/performance"),
            "piiFields", List.of("aadhaar", "pan", "bank_account", "phone", "email", "salary"),
            "authType", "OAuth2 + LDAP", "dataFormat", "JSON",
            "complianceReqs", List.of("DPDP_S5", "SHOPS_ESTABLISHMENT_ACT", "EPF_ACT")
        ));

        // EdTech
        SECTOR_ADAPTERS.put("EDTECH_LMS", Map.of(
            "name", "Learning Management System", "sector", "EDTECH", "protocol", "REST",
            "endpoints", List.of("/students", "/courses", "/assessments", "/certificates"),
            "piiFields", List.of("student_id", "aadhaar", "phone", "email", "academic_records"),
            "authType", "OAuth2", "dataFormat", "JSON",
            "complianceReqs", List.of("DPDP_S4", "DPDP_S9", "NEP_2020")
        ));
    }

    // Active ingestion pipelines
    private final List<Map<String, Object>> activePipelines = Collections.synchronizedList(new ArrayList<>());
    private final List<Map<String, Object>> ingestionLogs = Collections.synchronizedList(new ArrayList<>());

    /** Get all pre-built sector adapter templates */
    public Map<String, Map<String, Object>> getAdapterTemplates() {
        return SECTOR_ADAPTERS;
    }

    /** Get adapters for a specific sector */
    public List<Map<String, Object>> getAdaptersBySector(String sector) {
        List<Map<String, Object>> result = new ArrayList<>();
        SECTOR_ADAPTERS.forEach((key, val) -> {
            if (sector.equalsIgnoreCase(val.get("sector").toString())) {
                Map<String, Object> adapter = new LinkedHashMap<>(val);
                adapter.put("adapterCode", key);
                result.add(adapter);
            }
        });
        return result;
    }

    /** Create an ingestion pipeline from a template */
    public Map<String, Object> createPipeline(String adapterCode, Map<String, Object> config) {
        Map<String, Object> template = SECTOR_ADAPTERS.get(adapterCode);
        if (template == null) {
            return Map.of("error", "Unknown adapter: " + adapterCode);
        }

        String pipelineId = "PIPE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Map<String, Object> pipeline = new LinkedHashMap<>();
        pipeline.put("pipelineId", pipelineId);
        pipeline.put("adapterCode", adapterCode);
        pipeline.put("adapterName", template.get("name"));
        pipeline.put("sector", template.get("sector"));
        pipeline.put("status", "ACTIVE");
        pipeline.put("baseUrl", config.getOrDefault("baseUrl", "https://api.example.com"));
        pipeline.put("authConfig", config.getOrDefault("authType", template.get("authType")));
        pipeline.put("syncInterval", config.getOrDefault("syncInterval", "HOURLY"));
        pipeline.put("piiFieldsTracked", template.get("piiFields"));
        pipeline.put("complianceReqs", template.get("complianceReqs"));
        pipeline.put("recordsIngested", 0);
        pipeline.put("lastSyncAt", null);
        pipeline.put("createdAt", LocalDateTime.now().toString());

        activePipelines.add(pipeline);
        return pipeline;
    }

    /** Simulate an ingestion run */
    public Map<String, Object> runIngestion(String pipelineId) {
        Optional<Map<String, Object>> pipelineOpt = activePipelines.stream()
            .filter(p -> pipelineId.equals(p.get("pipelineId")))
            .findFirst();

        if (pipelineOpt.isEmpty()) {
            return Map.of("error", "Pipeline not found: " + pipelineId);
        }

        Map<String, Object> pipeline = pipelineOpt.get();
        Random rng = new Random();
        int recordCount = rng.nextInt(500) + 100;

        Map<String, Object> log = new LinkedHashMap<>();
        log.put("runId", "RUN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        log.put("pipelineId", pipelineId);
        log.put("adapterCode", pipeline.get("adapterCode"));
        log.put("status", "COMPLETED");
        log.put("recordsIngested", recordCount);
        log.put("piiDetected", rng.nextInt(50) + 10);
        log.put("consentVerified", rng.nextInt(40) + 10);
        log.put("anomaliesDetected", rng.nextInt(3));
        log.put("duration", rng.nextInt(5000) + 1000 + "ms");
        log.put("startedAt", LocalDateTime.now().minusSeconds(rng.nextInt(10)).toString());
        log.put("completedAt", LocalDateTime.now().toString());

        // Build lineage entry
        log.put("lineage", Map.of(
            "source", pipeline.get("adapterName"),
            "api", pipeline.get("adapterCode"),
            "processing", "NORMALIZE → PII_SCAN → CONSENT_CHECK",
            "storage", "UCM_DATABASE",
            "sharing", "NONE"
        ));

        ingestionLogs.add(log);
        pipeline.put("recordsIngested", (int) pipeline.getOrDefault("recordsIngested", 0) + recordCount);
        pipeline.put("lastSyncAt", LocalDateTime.now().toString());
        return log;
    }

    /** Get ingestion dashboard */
    public Map<String, Object> getDashboard() {
        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("totalAdapters", SECTOR_ADAPTERS.size());
        dashboard.put("activePipelines", activePipelines.size());
        dashboard.put("totalIngestionRuns", ingestionLogs.size());
        dashboard.put("totalRecordsIngested", activePipelines.stream()
            .mapToInt(p -> (int) p.getOrDefault("recordsIngested", 0)).sum());
        dashboard.put("sectorCoverage", Map.of(
            "BFSI", 4, "HEALTHCARE", 2, "INSURANCE", 1, "TELECOM", 1,
            "E_COMMERCE", 1, "GOVERNMENT", 1, "HRMS", 1, "EDTECH", 1
        ));
        dashboard.put("pipelines", activePipelines);
        dashboard.put("recentRuns", ingestionLogs.stream()
            .sorted((a, b) -> b.get("completedAt").toString().compareTo(a.get("completedAt").toString()))
            .limit(20).toList());
        return dashboard;
    }

    /** Get all active pipelines */
    public List<Map<String, Object>> getActivePipelines() {
        return activePipelines;
    }
}
