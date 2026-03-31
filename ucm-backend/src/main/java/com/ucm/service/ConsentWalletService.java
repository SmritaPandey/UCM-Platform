package com.ucm.service;

import com.ucm.model.*;
import com.ucm.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Consent Wallet Service — Data Principal's central consent store.
 * Aggregates all consents for a user and provides portfolio-style management.
 */
@Service
public class ConsentWalletService {

    private final ConsentWalletRepository walletRepo;
    private final ConsentRecordRepository consentRepo;

    public ConsentWalletService(ConsentWalletRepository walletRepo, ConsentRecordRepository consentRepo) {
        this.walletRepo = walletRepo;
        this.consentRepo = consentRepo;
    }

    /** Get or create wallet for a principal */
    public ConsentWallet getOrCreateWallet(Long principalId, String principalName) {
        Optional<ConsentWallet> existing = walletRepo.findByPrincipalId(principalId);
        if (existing.isPresent()) return refreshWallet(existing.get());

        ConsentWallet wallet = new ConsentWallet();
        wallet.setWalletId("WLT-" + UUID.randomUUID().toString().substring(0, 8));
        wallet.setPrincipalId(principalId);
        wallet.setPrincipalName(principalName);
        wallet.setCreatedAt(LocalDateTime.now().toString());
        wallet.setLastActivity(LocalDateTime.now().toString());
        return walletRepo.save(wallet);
    }

    /** Refresh wallet stats from consent records */
    private ConsentWallet refreshWallet(ConsentWallet wallet) {
        long total = consentRepo.count();
        wallet.setTotalConsents((int) total);
        wallet.setLastActivity(LocalDateTime.now().toString());
        return walletRepo.save(wallet);
    }

    public Optional<ConsentWallet> getByWalletId(String id) { return walletRepo.findByWalletId(id); }
    public Optional<ConsentWallet> getByPrincipal(Long id) { return walletRepo.findByPrincipalId(id); }
    public List<ConsentWallet> getAllWallets() { return walletRepo.findAll(); }

    public Map<String, Object> getStats() {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("totalWallets", walletRepo.count());
        List<ConsentWallet> all = walletRepo.findAll();
        s.put("totalConsentsManaged", all.stream().mapToInt(ConsentWallet::getTotalConsents).sum());
        return s;
    }
}
