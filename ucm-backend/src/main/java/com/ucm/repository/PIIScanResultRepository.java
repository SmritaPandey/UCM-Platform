package com.ucm.repository;

import com.ucm.model.PIIScanResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PIIScanResultRepository extends JpaRepository<PIIScanResult, Long> {
    List<PIIScanResult> findByScanId(String scanId);
    List<PIIScanResult> findByPiiType(String piiType);
    List<PIIScanResult> findByClassification(String classification);
    List<PIIScanResult> findByStatus(String status);
}
