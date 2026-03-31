/*
 * UCM Native — Merkle Tree Module
 * Implements binary Merkle tree for Consent Ledger Network (CLN).
 * Provides construction, proof generation, and verification.
 * No external dependencies — fully air-gap compatible.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../include/ucm_native.h"

/* Internal: hash two hex strings together */
static void hash_pair(const char *left, const char *right, char out[65]) {
    char combined[130];
    snprintf(combined, sizeof(combined), "%s%s", left, right);
    ucm_sha256_hex((const uint8_t *)combined, strlen(combined), out);
}

/* Build a Merkle tree from leaf hashes and return the root hash.
 * leaves: array of hex hash strings (each 64 chars + null)
 * count: number of leaves
 * root_out: output root hash (65 bytes)
 * tree_out: if non-NULL, receives all tree nodes (must be pre-allocated to 2*next_pow2(count) entries)
 * Returns: number of tree nodes, or -1 on error
 */
int ucm_merkle_build(const char leaves[][65], size_t count, char root_out[65],
                     char tree_out[][65], size_t *tree_size) {
    if (!leaves || count == 0 || !root_out) return -1;

    /* Find next power of 2 */
    size_t n = 1;
    while (n < count) n <<= 1;

    /* Allocate padded leaf layer */
    size_t total_nodes = 2 * n;
    char (*tree)[65] = (char (*)[65])calloc(total_nodes, 65);
    if (!tree) return -1;

    /* Copy leaves into bottom layer (indices n..2n-1) */
    size_t i;
    for (i = 0; i < count; i++) {
        memcpy(tree[n + i], leaves[i], 65);
    }
    /* Pad remaining leaves with zero hash */
    for (i = count; i < n; i++) {
        memset(tree[n + i], '0', 64);
        tree[n + i][64] = '\0';
    }

    /* Build tree bottom-up */
    for (i = n - 1; i >= 1; i--) {
        hash_pair(tree[2 * i], tree[2 * i + 1], tree[i]);
    }

    /* Copy root */
    memcpy(root_out, tree[1], 65);

    /* Copy tree if requested */
    if (tree_out && tree_size) {
        *tree_size = total_nodes;
        for (i = 0; i < total_nodes; i++) {
            memcpy(tree_out[i], tree[i], 65);
        }
    }

    free(tree);
    return (int)total_nodes;
}

/* Generate a Merkle proof for a leaf at the given index.
 * proof_out: array of sibling hashes along the path to root
 * proof_dirs: direction flags (0 = sibling is right, 1 = sibling is left)
 * Returns: proof length, or -1 on error
 */
int ucm_merkle_proof(const char leaves[][65], size_t count, size_t leaf_index,
                     char proof_out[][65], int *proof_dirs) {
    if (!leaves || count == 0 || leaf_index >= count || !proof_out || !proof_dirs) return -1;

    size_t n = 1;
    while (n < count) n <<= 1;

    size_t total_nodes = 2 * n;
    char (*tree)[65] = (char (*)[65])calloc(total_nodes, 65);
    if (!tree) return -1;

    size_t i;
    for (i = 0; i < count; i++) memcpy(tree[n + i], leaves[i], 65);
    for (i = count; i < n; i++) { memset(tree[n + i], '0', 64); tree[n + i][64] = '\0'; }
    for (i = n - 1; i >= 1; i--) hash_pair(tree[2 * i], tree[2 * i + 1], tree[i]);

    /* Walk from leaf to root collecting siblings */
    int depth = 0;
    size_t idx = n + leaf_index;
    while (idx > 1) {
        size_t sibling = (idx % 2 == 0) ? idx + 1 : idx - 1;
        memcpy(proof_out[depth], tree[sibling], 65);
        proof_dirs[depth] = (idx % 2 == 0) ? 0 : 1; /* 0=right, 1=left */
        depth++;
        idx /= 2;
    }

    free(tree);
    return depth;
}

/* Verify a Merkle proof against a known root.
 * Returns: 1 if valid, 0 if invalid
 */
int ucm_merkle_verify(const char *leaf_hash, const char proof[][65],
                      const int *proof_dirs, int proof_len, const char *expected_root) {
    if (!leaf_hash || !proof || !proof_dirs || !expected_root) return 0;

    char current[65];
    memcpy(current, leaf_hash, 65);

    int i;
    for (i = 0; i < proof_len; i++) {
        char next[65];
        if (proof_dirs[i] == 0) {
            hash_pair(current, proof[i], next);
        } else {
            hash_pair(proof[i], current, next);
        }
        memcpy(current, next, 65);
    }

    return (strcmp(current, expected_root) == 0) ? 1 : 0;
}
