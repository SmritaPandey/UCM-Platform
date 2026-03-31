package com.ucm.repository;

import com.ucm.model.ConsentPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ConsentPurposeRepository extends JpaRepository<ConsentPurpose, Long> {
    List<ConsentPurpose> findBySectorId(Long sectorId);
    List<ConsentPurpose> findBySectorIdAndActive(Long sectorId, Integer active);
}
