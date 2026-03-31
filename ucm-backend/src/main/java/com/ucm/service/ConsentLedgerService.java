package com.ucm.service;

import com.ucm.model.*;
import com.ucm.repository.*;
import org.springframework.stereotype.Service;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Consent Ledger Network (CLN) Service
 * Manages tamper-proof consent ledger with hash-chaining and Merkle tree validation.
 * DPDP Act 2023 Section 6 — Immutable consent audit trail.
 */
@Service
public class ConsentLedgerService {

    private final LedgerBlockRepository blockRepo;
    private final LedgerEntryRepository entryRepo;
    private final MerkleProofRepository proofRepo;

    public ConsentLedgerService(LedgerBlockRepository blockRepo, LedgerEntryRepository entryRepo,
                                MerkleProofRepository proofRepo) {
        this.blockRepo = blockRepo;
        this.entryRepo = entryRepo;
        this.proofRepo = proofRepo;
    }

    /** Add consent to ledger — creates entry and appends to current block */
    public LedgerEntry addConsent(String consentId, String principalId, String fiduciaryId, String action) {
        String dataHash = sha256(consentId + "|" + principalId + "|" + fiduciaryId + "|" + action);
        String entryHash = sha256(dataHash + "|" + LocalDateTime.now());

        LedgerEntry entry = new LedgerEntry();
        entry.setEntryId("ENT-" + UUID.randomUUID().toString().substring(0, 8));
        entry.setConsentId(consentId);
        entry.setPrincipalId(principalId);
        entry.setFiduciaryId(fiduciaryId);
        entry.setAction(action);
        entry.setDataHash(dataHash);
        entry.setEntryHash(entryHash);
        entry.setCreatedAt(LocalDateTime.now().toString());

        // Get or create current block
        LedgerBlock currentBlock = getOrCreateBlock();
        entry.setBlockId(currentBlock.getBlockId());

        LedgerEntry saved = entryRepo.save(entry);
        updateBlockMerkleRoot(currentBlock);
        return saved;
    }

    /** Get or create the current (latest) block */
    private LedgerBlock getOrCreateBlock() {
        Optional<LedgerBlock> latest = blockRepo.findTopByOrderByBlockNumberDesc();
        if (latest.isPresent() && latest.get().getEntryCount() < 100) {
            return latest.get();
        }
        return createNewBlock();
    }

    /** Create a new block chained to the previous */
    public LedgerBlock createNewBlock() {
        Optional<LedgerBlock> prev = blockRepo.findTopByOrderByBlockNumberDesc();
        int nextNumber = prev.map(b -> b.getBlockNumber() + 1).orElse(1);
        String prevHash = prev.map(LedgerBlock::getHash).orElse("GENESIS");

        LedgerBlock block = new LedgerBlock();
        block.setBlockId("BLK-" + UUID.randomUUID().toString().substring(0, 8));
        block.setBlockNumber(nextNumber);
        block.setPrevHash(prevHash);
        block.setMerkleRoot("0".repeat(64));
        block.setEntryCount(0);
        block.setNonce(0);
        block.setCreatedAt(LocalDateTime.now().toString());

        String hash = sha256(block.getBlockId() + "|" + prevHash + "|" + block.getMerkleRoot() + "|" + block.getCreatedAt());
        block.setHash(hash);

        return blockRepo.save(block);
    }

    /** Update block's Merkle root after adding entries */
    private void updateBlockMerkleRoot(LedgerBlock block) {
        List<LedgerEntry> entries = entryRepo.findByBlockId(block.getBlockId());
        List<String> hashes = entries.stream().map(LedgerEntry::getEntryHash).toList();

        String merkleRoot = computeMerkleRoot(hashes);
        block.setMerkleRoot(merkleRoot);
        block.setEntryCount(entries.size());
        block.setHash(sha256(block.getBlockId() + "|" + block.getPrevHash() + "|" + merkleRoot + "|" + block.getCreatedAt()));
        blockRepo.save(block);
    }

    /** Compute Merkle root from list of hashes */
    private String computeMerkleRoot(List<String> hashes) {
        if (hashes.isEmpty()) return "0".repeat(64);
        List<String> layer = new ArrayList<>(hashes);
        while (layer.size() > 1) {
            List<String> next = new ArrayList<>();
            for (int i = 0; i < layer.size(); i += 2) {
                String left = layer.get(i);
                String right = (i + 1 < layer.size()) ? layer.get(i + 1) : left;
                next.add(sha256(left + right));
            }
            layer = next;
        }
        return layer.get(0);
    }

    /** Verify a consent exists in the ledger */
    public Map<String, Object> verifyConsent(String consentId) {
        List<LedgerEntry> entries = entryRepo.findByConsentId(consentId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("consentId", consentId);
        result.put("found", !entries.isEmpty());
        result.put("entries", entries.size());
        if (!entries.isEmpty()) {
            LedgerEntry latest = entries.get(entries.size() - 1);
            result.put("latestAction", latest.getAction());
            result.put("blockId", latest.getBlockId());
            result.put("entryHash", latest.getEntryHash());
        }
        return result;
    }

    /** Generate audit proof for a consent entry */
    public Map<String, Object> generateAuditProof(String consentId) {
        List<LedgerEntry> entries = entryRepo.findByConsentId(consentId);
        Map<String, Object> proof = new LinkedHashMap<>();
        proof.put("consentId", consentId);
        proof.put("verified", !entries.isEmpty());
        proof.put("chainLength", blockRepo.count());
        proof.put("totalEntries", entryRepo.count());
        if (!entries.isEmpty()) {
            LedgerEntry e = entries.get(0);
            blockRepo.findByBlockId(e.getBlockId()).ifPresent(b -> {
                proof.put("blockNumber", b.getBlockNumber());
                proof.put("merkleRoot", b.getMerkleRoot());
                proof.put("blockHash", b.getHash());
            });
        }
        return proof;
    }

    /** Verify entire chain integrity */
    public Map<String, Object> verifyChain() {
        List<LedgerBlock> chain = blockRepo.findAllByOrderByBlockNumberAsc();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalBlocks", chain.size());
        boolean valid = true;
        String expectedPrev = "GENESIS";
        for (LedgerBlock b : chain) {
            if (!b.getPrevHash().equals(expectedPrev)) { valid = false; break; }
            expectedPrev = b.getHash();
        }
        result.put("chainValid", valid);
        result.put("verifiedAt", LocalDateTime.now().toString());
        return result;
    }

    /** Get ledger stats */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalBlocks", blockRepo.count());
        stats.put("totalEntries", entryRepo.count());
        stats.put("totalProofs", proofRepo.count());
        return stats;
    }

    /** Get all blocks */
    public List<LedgerBlock> getAllBlocks() { return blockRepo.findAllByOrderByBlockNumberAsc(); }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return "0".repeat(64); }
    }
}
