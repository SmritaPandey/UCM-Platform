package com.ucm.repository;

import com.ucm.model.ConsentTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ConsentTemplateRepository extends JpaRepository<ConsentTemplate, Long> {
    List<ConsentTemplate> findBySectorIdAndActive(Long sectorId, Integer active);
    List<ConsentTemplate> findBySectorId(Long sectorId);
}
