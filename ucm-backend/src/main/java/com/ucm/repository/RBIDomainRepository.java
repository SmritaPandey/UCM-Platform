package com.ucm.repository;

import com.ucm.model.RBIDomain;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RBIDomainRepository extends JpaRepository<RBIDomain, Long> {
    Optional<RBIDomain> findByDomainCode(String domainCode);
}
