package com.ucm.repository;

import com.ucm.model.DataPrincipal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface DataPrincipalRepository extends JpaRepository<DataPrincipal, Long> {
    Optional<DataPrincipal> findByExternalId(String externalId);
}
