package com.ucm.repository;
import com.ucm.model.TrustFramework;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
public interface TrustFrameworkRepository extends JpaRepository<TrustFramework, Long> {
    Optional<TrustFramework> findByOrgId(String orgId);
    List<TrustFramework> findByActive(Integer active);
    List<TrustFramework> findBySectorCode(String sectorCode);
}
