package com.ucm.repository;

import com.ucm.model.ConsentArtifact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConsentArtifactRepository extends JpaRepository<ConsentArtifact, Long> {
    Optional<ConsentArtifact> findByArtifactId(String artifactId);
    List<ConsentArtifact> findByConsentId(String consentId);
    Optional<ConsentArtifact> findTopByOrderByIdDesc();
}
