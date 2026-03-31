package com.ucm.repository;

import com.ucm.model.PlatformSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlatformSettingsRepository extends JpaRepository<PlatformSettings, Long> {

    Optional<PlatformSettings> findBySettingKey(String settingKey);

    List<PlatformSettings> findByCategory(String category);

    List<PlatformSettings> findAllByOrderByCategoryAscSettingKeyAsc();
}
