package com.ucm.controller;

import com.ucm.model.PlatformSettings;
import com.ucm.service.SettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/settings")
@CrossOrigin(origins = "*")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    /** GET /api/v1/settings — all settings as flat map */
    @GetMapping
    public ResponseEntity<Map<String, String>> getAllSettings() {
        return ResponseEntity.ok(settingsService.getAllSettingsMap());
    }

    /** GET /api/v1/settings/full — all settings with metadata */
    @GetMapping("/full")
    public ResponseEntity<List<PlatformSettings>> getAllSettingsFull() {
        return ResponseEntity.ok(settingsService.getAllSettings());
    }

    /** GET /api/v1/settings/grouped — settings grouped by category */
    @GetMapping("/grouped")
    public ResponseEntity<Map<String, List<PlatformSettings>>> getGrouped() {
        return ResponseEntity.ok(settingsService.getGroupedByCategory());
    }

    /** GET /api/v1/settings/category/{category} — by category */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<PlatformSettings>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(settingsService.getByCategory(category));
    }

    /** PUT /api/v1/settings/{key} — update single setting */
    @PutMapping("/{key}")
    public ResponseEntity<PlatformSettings> updateSetting(
            @PathVariable String key,
            @RequestBody Map<String, String> body) {
        String value = body.getOrDefault("value", "");
        String updatedBy = body.getOrDefault("updatedBy", "admin");
        return ResponseEntity.ok(settingsService.updateSetting(key, value, updatedBy));
    }

    /** PUT /api/v1/settings — bulk update */
    @PutMapping
    public ResponseEntity<Map<String, String>> bulkUpdate(@RequestBody Map<String, String> updates) {
        String updatedBy = updates.getOrDefault("_updatedBy", "admin");
        updates.remove("_updatedBy");
        return ResponseEntity.ok(settingsService.bulkUpdate(updates, updatedBy));
    }
}
