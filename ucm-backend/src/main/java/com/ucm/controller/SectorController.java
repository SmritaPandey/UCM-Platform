package com.ucm.controller;

import com.ucm.model.Sector;
import com.ucm.engine.FormEngineService;
import com.ucm.service.SectorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sectors")
@CrossOrigin(origins = "*")
public class SectorController {

    private final SectorService sectorService;
    private final FormEngineService formEngine;

    public SectorController(SectorService sectorService, FormEngineService formEngine) {
        this.sectorService = sectorService;
        this.formEngine = formEngine;
    }

    @GetMapping
    public ResponseEntity<List<Sector>> getAllSectors() {
        return ResponseEntity.ok(sectorService.getAllActiveSectors());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getSector(@PathVariable Long id) {
        Map<String, Object> view = sectorService.getFullSectorView(id);
        if (view.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(view);
    }

    @GetMapping("/{id}/consent-template")
    public ResponseEntity<Map<String, Object>> getConsentTemplate(@PathVariable Long id) {
        Map<String, Object> template = sectorService.getConsentTemplate(id);
        if (template.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(template);
    }

    @GetMapping("/{id}/form-schema")
    public ResponseEntity<Map<String, Object>> getFormSchema(
            @PathVariable Long id,
            @RequestParam(required = false) Long purposeId,
            @RequestParam(required = false, defaultValue = "en") String language,
            @RequestParam(required = false, defaultValue = "WEB") String channel) {
        return ResponseEntity.ok(formEngine.generateFormSchema(id, purposeId, language, channel));
    }

    @PostMapping
    public ResponseEntity<Sector> registerSector(@RequestBody Sector sector) {
        return ResponseEntity.ok(sectorService.registerSector(sector));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Sector> updateSector(@PathVariable Long id, @RequestBody Sector updates) {
        return sectorService.getSectorById(id).map(sector -> {
            if (updates.getName() != null) sector.setName(updates.getName());
            if (updates.getDescription() != null) sector.setDescription(updates.getDescription());
            if (updates.getRiskLevel() != null) sector.setRiskLevel(updates.getRiskLevel());
            if (updates.getRegulatoryBody() != null) sector.setRegulatoryBody(updates.getRegulatoryBody());
            if (updates.getIcon() != null) sector.setIcon(updates.getIcon());
            return ResponseEntity.ok(sectorService.registerSector(sector));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSector(@PathVariable Long id) {
        return sectorService.getSectorById(id).map(sector -> {
            sector.setActive(0);
            sectorService.registerSector(sector);
            return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
}

