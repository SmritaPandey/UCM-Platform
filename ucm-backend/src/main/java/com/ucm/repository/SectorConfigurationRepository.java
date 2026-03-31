package com.ucm.repository;

import com.ucm.model.SectorConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface SectorConfigurationRepository extends JpaRepository<SectorConfiguration, Long> {
    Optional<SectorConfiguration> findBySectorId(Long sectorId);
}
