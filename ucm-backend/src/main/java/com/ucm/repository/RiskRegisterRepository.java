package com.ucm.repository;

import com.ucm.model.RiskRegister;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RiskRegisterRepository extends JpaRepository<RiskRegister, Long> {
    Optional<RiskRegister> findByRiskId(String riskId);
    List<RiskRegister> findBySectorCode(String sectorCode);
    List<RiskRegister> findByStatus(String status);
    List<RiskRegister> findByRiskLevel(String riskLevel);
    List<RiskRegister> findByCategory(String category);
}
