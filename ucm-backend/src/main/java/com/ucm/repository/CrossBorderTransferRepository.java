package com.ucm.repository;

import com.ucm.model.CrossBorderTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CrossBorderTransferRepository extends JpaRepository<CrossBorderTransfer, Long> {
    Optional<CrossBorderTransfer> findByTransferId(String transferId);
    List<CrossBorderTransfer> findByFiduciaryId(Long fiduciaryId);
    List<CrossBorderTransfer> findByPrincipalId(Long principalId);
    List<CrossBorderTransfer> findByStatus(String status);
    List<CrossBorderTransfer> findByDestinationCountry(String country);
}
