package com.ucm.repository;

import com.ucm.model.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PolicyRepository extends JpaRepository<Policy, Long> {
    Optional<Policy> findByPolicyId(String policyId);
    List<Policy> findBySectorCode(String sectorCode);
    List<Policy> findByStatus(String status);
    List<Policy> findBySectorCodeAndStatus(String sectorCode, String status);
    List<Policy> findByCategory(String category);
    List<Policy> findBySectorCodeAndCategory(String sectorCode, String category);
}
