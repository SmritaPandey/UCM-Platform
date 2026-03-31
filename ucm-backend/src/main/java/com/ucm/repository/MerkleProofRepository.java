package com.ucm.repository;
import com.ucm.model.MerkleProof;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MerkleProofRepository extends JpaRepository<MerkleProof, Long> {
    List<MerkleProof> findByConsentId(String consentId);
    List<MerkleProof> findByBlockId(String blockId);
}
