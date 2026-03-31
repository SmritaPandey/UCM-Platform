package com.ucm.service;

import com.ucm.model.PlatformSettings;
import com.ucm.repository.PlatformSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SettingsService {

    private final PlatformSettingsRepository settingsRepo;

    public SettingsService(PlatformSettingsRepository settingsRepo) {
        this.settingsRepo = settingsRepo;
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    /** Get all settings as a flat key-value map */
    public Map<String, String> getAllSettingsMap() {
        return settingsRepo.findAllByOrderByCategoryAscSettingKeyAsc().stream()
                .collect(Collectors.toMap(
                        PlatformSettings::getSettingKey,
                        PlatformSettings::getSettingValue,
                        (a, b) -> b,
                        LinkedHashMap::new
                ));
    }

    /** Get all settings as full objects (with metadata) */
    public List<PlatformSettings> getAllSettings() {
        return settingsRepo.findAllByOrderByCategoryAscSettingKeyAsc();
    }

    /** Get settings by category */
    public List<PlatformSettings> getByCategory(String category) {
        return settingsRepo.findByCategory(category.toUpperCase());
    }

    /** Get single setting value */
    public Optional<String> getSetting(String key) {
        return settingsRepo.findBySettingKey(key).map(PlatformSettings::getSettingValue);
    }

    /** Update a single setting */
    @Transactional
    public PlatformSettings updateSetting(String key, String value, String updatedBy) {
        PlatformSettings setting = settingsRepo.findBySettingKey(key)
                .orElseThrow(() -> new IllegalArgumentException("Setting not found: " + key));
        setting.setSettingValue(value);
        setting.setUpdatedBy(updatedBy);
        setting.setUpdatedAt(now());
        return settingsRepo.save(setting);
    }

    /** Bulk update settings */
    @Transactional
    public Map<String, String> bulkUpdate(Map<String, String> updates, String updatedBy) {
        updates.forEach((key, value) -> {
            settingsRepo.findBySettingKey(key).ifPresent(setting -> {
                setting.setSettingValue(value);
                setting.setUpdatedBy(updatedBy);
                setting.setUpdatedAt(now());
                settingsRepo.save(setting);
            });
        });
        return getAllSettingsMap();
    }

    /** Get settings grouped by category */
    public Map<String, List<PlatformSettings>> getGroupedByCategory() {
        return settingsRepo.findAllByOrderByCategoryAscSettingKeyAsc().stream()
                .collect(Collectors.groupingBy(PlatformSettings::getCategory, LinkedHashMap::new, Collectors.toList()));
    }
}
