package com.ucm.repository;

import com.ucm.model.ComplianceMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ComplianceMappingRepository extends JpaRepository<ComplianceMapping, Long> {
    Optional<ComplianceMapping> findByComplianceRefId(String complianceRefId);
    List<ComplianceMapping> findByFeatureModule(String featureModule);
    List<ComplianceMapping> findBySystemAction(String systemAction);
    List<ComplianceMapping> findByDpdpSection(String dpdpSection);
    List<ComplianceMapping> findByActive(Integer active);
}
