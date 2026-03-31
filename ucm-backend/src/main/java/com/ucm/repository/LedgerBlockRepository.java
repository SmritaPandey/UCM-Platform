package com.ucm.repository;
import com.ucm.model.LedgerBlock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
public interface LedgerBlockRepository extends JpaRepository<LedgerBlock, Long> {
    Optional<LedgerBlock> findByBlockId(String blockId);
    Optional<LedgerBlock> findByHash(String hash);
    Optional<LedgerBlock> findTopByOrderByBlockNumberDesc();
    List<LedgerBlock> findAllByOrderByBlockNumberAsc();
    long count();
}
