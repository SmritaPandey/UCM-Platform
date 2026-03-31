package com.ucm.repository;

import com.ucm.model.ApiConnector;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ApiConnectorRepository extends JpaRepository<ApiConnector, Long> {
    Optional<ApiConnector> findByConnectorId(String connectorId);
    List<ApiConnector> findBySectorCode(String sectorCode);
    List<ApiConnector> findByStatus(String status);
}
