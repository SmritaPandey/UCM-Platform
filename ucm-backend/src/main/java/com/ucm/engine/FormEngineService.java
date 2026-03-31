package com.ucm.engine;

import com.ucm.model.Sector;
import com.ucm.model.SectorConfiguration;
import com.ucm.model.ConsentPurpose;
import com.ucm.repository.SectorRepository;
import com.ucm.repository.SectorConfigurationRepository;
import com.ucm.repository.ConsentPurposeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Adaptive Form Engine — generates dynamic consent form schemas
 * based on sector, purpose, data categories, and risk level.
 */
@Service
public class FormEngineService {

    private final SectorRepository sectorRepo;
    private final SectorConfigurationRepository configRepo;
    private final ConsentPurposeRepository purposeRepo;
    private final ObjectMapper objectMapper;

    public FormEngineService(SectorRepository sectorRepo,
                             SectorConfigurationRepository configRepo,
                             ConsentPurposeRepository purposeRepo) {
        this.sectorRepo = sectorRepo;
        this.configRepo = configRepo;
        this.purposeRepo = purposeRepo;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Generate an adaptive consent form schema for a given sector and purpose.
     * The form adapts based on:
     * - Sector configuration (required/optional fields, consent methods)
     * - Purpose (mandatory vs optional)
     * - Risk level (additional fields for high-risk sectors)
     * - Dark pattern prevention rules
     */
    public Map<String, Object> generateFormSchema(Long sectorId, Long purposeId,
                                                   String language, String channel) {
        Map<String, Object> formSchema = new LinkedHashMap<>();

        Sector sector = sectorRepo.findById(sectorId)
                .orElseThrow(() -> new IllegalArgumentException("Sector not found: " + sectorId));

        SectorConfiguration config = configRepo.findBySectorId(sectorId)
                .orElseThrow(() -> new IllegalArgumentException("Configuration not found for sector: " + sectorId));

        formSchema.put("formId", UUID.randomUUID().toString());
        formSchema.put("sectorCode", sector.getCode());
        formSchema.put("sectorName", sector.getName());
        formSchema.put("riskLevel", sector.getRiskLevel().toString());
        formSchema.put("language", language != null ? language : "en");
        formSchema.put("channel", channel != null ? channel : "WEB");

        // Parse consent methods
        try {
            List<String> methods = objectMapper.readValue(config.getConsentMethods(), List.class);
            formSchema.put("availableConsentMethods", methods);
        } catch (Exception e) {
            formSchema.put("availableConsentMethods", List.of("TEXT"));
        }

        // Build form sections
        List<Map<String, Object>> sections = new ArrayList<>();

        // Section 1: Identity/Principal Information
        Map<String, Object> identitySection = new LinkedHashMap<>();
        identitySection.put("id", "identity");
        identitySection.put("title", "Your Information");
        identitySection.put("description", "Please provide your identification details");
        try {
            identitySection.put("fields", objectMapper.readValue(config.getRequiredFields(), List.class));
        } catch (Exception e) {
            identitySection.put("fields", List.of());
        }
        identitySection.put("required", true);
        sections.add(identitySection);

        // Section 2: Consent Purpose Selection
        Map<String, Object> purposeSection = new LinkedHashMap<>();
        purposeSection.put("id", "purpose");
        purposeSection.put("title", "Consent Purpose");
        purposeSection.put("description", "Select the purposes for which you are granting consent");

        List<ConsentPurpose> purposes = purposeRepo.findBySectorIdAndActive(sectorId, 1);
        List<Map<String, Object>> purposeFields = new ArrayList<>();
        for (ConsentPurpose p : purposes) {
            Map<String, Object> field = new LinkedHashMap<>();
            field.put("name", "purpose_" + p.getCode());
            field.put("type", "checkbox");
            field.put("label", p.getName());
            field.put("description", p.getDescription());
            field.put("required", p.getMandatory() == 1);
            // Dark pattern prevention: mandatory purposes are pre-checked, optional are NOT
            field.put("defaultValue", p.getMandatory() == 1);
            field.put("disabled", p.getMandatory() == 1); // Can't uncheck mandatory
            purposeFields.add(field);
        }
        purposeSection.put("fields", purposeFields);
        sections.add(purposeSection);

        // Section 3: Optional Fields
        if (config.getOptionalFields() != null) {
            Map<String, Object> optionalSection = new LinkedHashMap<>();
            optionalSection.put("id", "optional");
            optionalSection.put("title", "Additional Information (Optional)");
            optionalSection.put("description", "These fields are optional. You may skip them.");
            try {
                optionalSection.put("fields", objectMapper.readValue(config.getOptionalFields(), List.class));
            } catch (Exception e) {
                optionalSection.put("fields", List.of());
            }
            optionalSection.put("required", false);
            sections.add(optionalSection);
        }

        // Section 4: Data Categories (for HIGH risk sectors, more granular control)
        if (sector.getRiskLevel().numericValue() >= 3) {
            Map<String, Object> dataSection = new LinkedHashMap<>();
            dataSection.put("id", "data_categories");
            dataSection.put("title", "Data Categories");
            dataSection.put("description", "This is a high-risk sector. Please review the types of data that will be processed.");
            dataSection.put("fields", generateDataCategoryFields(sector.getCode()));
            dataSection.put("required", true);
            sections.add(dataSection);
        }

        // Section 5: Consent Confirmation
        Map<String, Object> confirmSection = new LinkedHashMap<>();
        confirmSection.put("id", "confirmation");
        confirmSection.put("title", "Consent Confirmation");
        confirmSection.put("description", "Please review and confirm your consent");
        List<Map<String, Object>> confirmFields = new ArrayList<>();

        Map<String, Object> consentCheckbox = new LinkedHashMap<>();
        consentCheckbox.put("name", "consent_confirmation");
        consentCheckbox.put("type", "checkbox");
        consentCheckbox.put("label", "I have read and understood the consent notice. I voluntarily grant my consent.");
        consentCheckbox.put("required", true);
        consentCheckbox.put("defaultValue", false); // Dark pattern prevention: never pre-checked
        confirmFields.add(consentCheckbox);

        Map<String, Object> captureMode = new LinkedHashMap<>();
        captureMode.put("name", "capture_mode");
        captureMode.put("type", "select");
        captureMode.put("label", "How would you like to provide consent?");
        try {
            captureMode.put("options", objectMapper.readValue(config.getConsentMethods(), List.class));
        } catch (Exception e) {
            captureMode.put("options", List.of("TEXT"));
        }
        captureMode.put("required", true);
        confirmFields.add(captureMode);

        confirmSection.put("fields", confirmFields);
        sections.add(confirmSection);

        formSchema.put("sections", sections);

        // Dark pattern prevention metadata
        Map<String, Object> darkPatternPrevention = new LinkedHashMap<>();
        darkPatternPrevention.put("noPreCheckedOptional", true);
        darkPatternPrevention.put("equalProminenceGrantDeny", true);
        darkPatternPrevention.put("clearLanguage", true);
        darkPatternPrevention.put("noHiddenConsent", true);
        darkPatternPrevention.put("easyWithdrawal", true);
        formSchema.put("darkPatternPrevention", darkPatternPrevention);

        // Template config from sector
        try {
            if (config.getTemplateConfig() != null) {
                formSchema.put("layoutConfig", objectMapper.readValue(config.getTemplateConfig(), Map.class));
            }
        } catch (Exception e) {
            // ignore
        }

        formSchema.put("dataRetentionDays", config.getDataRetentionDays());

        // Regulatory references
        try {
            if (config.getRegulatoryRefs() != null) {
                formSchema.put("regulatoryReferences", objectMapper.readValue(config.getRegulatoryRefs(), List.class));
            }
        } catch (Exception e) {
            // ignore
        }

        return formSchema;
    }

    private List<Map<String, Object>> generateDataCategoryFields(String sectorCode) {
        List<Map<String, Object>> fields = new ArrayList<>();

        Map<String, List<String>> sectorDataCategories = Map.of(
                "BFSI", List.of("Financial Data", "KYC Data", "Transaction History", "Credit Score", "Account Details"),
                "HEALTHCARE", List.of("Medical Records", "Treatment History", "Diagnostic Reports", "Prescription Data", "Genetic Data"),
                "TELECOM", List.of("Call Data Records", "Location Data", "Usage Patterns", "Device Information", "Network Data"),
                "INSURANCE", List.of("Policy Data", "Claims History", "Medical Reports", "Risk Profiles", "Nominee Details"),
                "GOVERNMENT", List.of("Aadhaar Data", "PAN Data", "Service Records", "Benefit History", "Address Data"),
                "SOCIAL_MEDIA", List.of("Profile Data", "Posts & Content", "Connections", "Activity Logs", "Location History")
        );

        List<String> categories = sectorDataCategories.getOrDefault(sectorCode,
                List.of("Personal Information", "Contact Details", "Usage Data"));

        for (String category : categories) {
            Map<String, Object> field = new LinkedHashMap<>();
            field.put("name", "data_cat_" + category.toLowerCase().replace(" ", "_"));
            field.put("type", "checkbox");
            field.put("label", category);
            field.put("required", false);
            field.put("defaultValue", false);
            fields.add(field);
        }

        return fields;
    }
}
