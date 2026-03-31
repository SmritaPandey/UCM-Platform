package com.ucm.repository;

import com.ucm.model.BreachIncident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BreachIncidentRepository extends JpaRepository<BreachIncident, Long> {
    Optional<BreachIncident> findByIncidentId(String incidentId);
    List<BreachIncident> findByFiduciaryId(Long fiduciaryId);
    List<BreachIncident> findBySectorId(Long sectorId);
    List<BreachIncident> findByStatus(String status);
}
