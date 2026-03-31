package com.ucm.service;

import com.ucm.model.Sector;
import com.ucm.model.SectorConfiguration;
import com.ucm.model.ConsentPurpose;
import com.ucm.model.ConsentTemplate;
import com.ucm.repository.SectorRepository;
import com.ucm.repository.SectorConfigurationRepository;
import com.ucm.repository.ConsentPurposeRepository;
import com.ucm.repository.ConsentTemplateRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SectorService {

    private final SectorRepository sectorRepo;
    private final SectorConfigurationRepository configRepo;
    private final ConsentPurposeRepository purposeRepo;
    private final ConsentTemplateRepository templateRepo;

    public SectorService(SectorRepository sectorRepo,
                         SectorConfigurationRepository configRepo,
                         ConsentPurposeRepository purposeRepo,
                         ConsentTemplateRepository templateRepo) {
        this.sectorRepo = sectorRepo;
        this.configRepo = configRepo;
        this.purposeRepo = purposeRepo;
        this.templateRepo = templateRepo;
    }

    public List<Sector> getAllActiveSectors() {
        return sectorRepo.findByActive(1);
    }

    public Optional<Sector> getSectorById(Long id) {
        return sectorRepo.findById(id);
    }

    public Optional<Sector> getSectorByCode(String code) {
        return sectorRepo.findByCode(code);
    }

    public Optional<SectorConfiguration> getConfiguration(Long sectorId) {
        return configRepo.findBySectorId(sectorId);
    }

    public List<ConsentPurpose> getPurposes(Long sectorId) {
        return purposeRepo.findBySectorIdAndActive(sectorId, 1);
    }

    public List<ConsentTemplate> getTemplates(Long sectorId) {
        return templateRepo.findBySectorIdAndActive(sectorId, 1);
    }

    public Sector registerSector(Sector sector) {
        return sectorRepo.save(sector);
    }

    public SectorConfiguration saveConfiguration(SectorConfiguration config) {
        return configRepo.save(config);
    }

    /** Returns a complete sector view with configuration, purposes, and templates */
    public Map<String, Object> getFullSectorView(Long sectorId) {
        Map<String, Object> view = new LinkedHashMap<>();

        sectorRepo.findById(sectorId).ifPresent(sector -> {
            view.put("sector", sector);
            configRepo.findBySectorId(sectorId).ifPresent(config -> view.put("configuration", config));
            view.put("purposes", purposeRepo.findBySectorIdAndActive(sectorId, 1));
            view.put("templates", templateRepo.findBySectorIdAndActive(sectorId, 1));
        });

        return view;
    }

    /** Get consent template for a specific sector — the form schema that drives the adaptive form engine */
    public Map<String, Object> getConsentTemplate(Long sectorId) {
        Map<String, Object> template = new LinkedHashMap<>();

        sectorRepo.findById(sectorId).ifPresent(sector -> {
            template.put("sectorCode", sector.getCode());
            template.put("sectorName", sector.getName());
            template.put("riskLevel", sector.getRiskLevel());

            configRepo.findBySectorId(sectorId).ifPresent(config -> {
                template.put("consentMethods", config.getConsentMethods());
                template.put("requiredFields", config.getRequiredFields());
                template.put("optionalFields", config.getOptionalFields());
                template.put("templateConfig", config.getTemplateConfig());
                template.put("regulatoryRefs", config.getRegulatoryRefs());
                template.put("dataRetentionDays", config.getDataRetentionDays());
            });

            template.put("purposes", purposeRepo.findBySectorIdAndActive(sectorId, 1));
            template.put("templates", templateRepo.findBySectorIdAndActive(sectorId, 1));
        });

        return template;
    }
}
