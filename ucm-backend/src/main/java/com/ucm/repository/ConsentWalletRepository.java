package com.ucm.repository;
import com.ucm.model.ConsentWallet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ConsentWalletRepository extends JpaRepository<ConsentWallet, Long> {
    Optional<ConsentWallet> findByWalletId(String walletId);
    Optional<ConsentWallet> findByPrincipalId(Long principalId);
}
