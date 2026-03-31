/*
 * UCM Native — Consent Ledger Chain Module
 * Implements block-based consent ledger with hash-chaining.
 * Each block contains a Merkle root of consent entries.
 * Supports offline verification (air-gapped).
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../include/ucm_native.h"

/* Compute block hash: SHA-256(blockId|prevHash|merkleRoot|timestamp|nonce) */
void ucm_ledger_block_hash(const UCMLedgerBlock *block, char out[65]) {
    if (!block || !out) return;
    char payload[1024];
    snprintf(payload, sizeof(payload), "%s|%s|%s|%s|%u",
             block->block_id, block->prev_hash, block->merkle_root,
             block->timestamp, block->nonce);
    ucm_sha256_hex((const uint8_t *)payload, strlen(payload), out);
}

/* Verify a chain of ledger blocks.
 * Returns: 1 if valid, 0 if chain broken or tampered
 */
int ucm_ledger_chain_verify(const UCMLedgerBlock *blocks, size_t count) {
    if (!blocks || count == 0) return 1; /* Empty chain is valid */

    const char *expected_prev = "GENESIS";
    char computed[65];
    size_t i;

    for (i = 0; i < count; i++) {
        /* Verify previous hash linkage */
        if (strcmp(blocks[i].prev_hash, expected_prev) != 0) {
            return 0;
        }

        /* Compute and verify block hash */
        ucm_ledger_block_hash(&blocks[i], computed);
        if (strcmp(computed, blocks[i].hash) != 0) {
            return 0;
        }

        expected_prev = blocks[i].hash;
    }

    return 1;
}

/* Compute consent entry hash for inclusion in Merkle tree.
 * SHA-256(consentId|principalId|fiduciaryId|action|timestamp|dataHash)
 */
void ucm_consent_entry_hash(const UCMConsentEntry *entry, char out[65]) {
    if (!entry || !out) return;
    char payload[512];
    snprintf(payload, sizeof(payload), "%s|%s|%s|%s|%s|%s",
             entry->consent_id, entry->principal_id, entry->fiduciary_id,
             entry->action, entry->timestamp, entry->data_hash);
    ucm_sha256_hex((const uint8_t *)payload, strlen(payload), out);
}

/* Create a new block from consent entries.
 * Hashes all entries, builds Merkle tree, computes block hash.
 * block must have block_id, prev_hash, timestamp pre-filled.
 */
int ucm_ledger_create_block(UCMLedgerBlock *block, const UCMConsentEntry *entries,
                            size_t entry_count) {
    if (!block || !entries || entry_count == 0) return -1;

    /* Hash each entry */
    char (*leaf_hashes)[65] = (char (*)[65])calloc(entry_count, 65);
    if (!leaf_hashes) return -1;

    size_t i;
    for (i = 0; i < entry_count; i++) {
        ucm_consent_entry_hash(&entries[i], leaf_hashes[i]);
    }

    /* Build Merkle tree and get root */
    ucm_merkle_build(leaf_hashes, entry_count, block->merkle_root, NULL, NULL);

    block->entry_count = (uint32_t)entry_count;
    block->nonce = 0;

    /* Compute block hash */
    ucm_ledger_block_hash(block, block->hash);

    free(leaf_hashes);
    return 0;
}
