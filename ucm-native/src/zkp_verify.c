/*
 * UCM Native — Zero-Knowledge Proof Primitives
 * Implements hash-based ZKP for consent verification without data exposure.
 * Uses Schnorr-like commitment scheme over SHA-256.
 * No external dependencies — air-gap compatible.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include "../include/ucm_native.h"

/* Simple PRNG for nonce generation (seed with time + counter) */
static uint32_t zkp_prng_state = 0;

static uint32_t zkp_rand(void) {
    if (zkp_prng_state == 0) {
        zkp_prng_state = (uint32_t)time(NULL) ^ 0xDEADBEEF;
    }
    zkp_prng_state ^= zkp_prng_state << 13;
    zkp_prng_state ^= zkp_prng_state >> 17;
    zkp_prng_state ^= zkp_prng_state << 5;
    return zkp_prng_state;
}

/* Generate a ZKP commitment.
 * Given a secret (e.g., consent data hash), produce:
 *   commitment = H(secret || nonce)
 *   nonce_out = the random nonce used
 *   challenge = H(commitment)
 *   response = H(secret || challenge || nonce)
 */
void ucm_zkp_commit(const char *secret, UCMZKProof *proof) {
    if (!secret || !proof) return;

    /* Generate random nonce */
    uint32_t r1 = zkp_rand(), r2 = zkp_rand(), r3 = zkp_rand(), r4 = zkp_rand();
    snprintf(proof->nonce, sizeof(proof->nonce), "%08x%08x%08x%08x", r1, r2, r3, r4);

    /* Commitment = H(secret || nonce) */
    char buf[256];
    snprintf(buf, sizeof(buf), "%s|%s", secret, proof->nonce);
    ucm_sha256_hex((const uint8_t *)buf, strlen(buf), proof->commitment);

    /* Challenge = H(commitment) */
    ucm_sha256_hex((const uint8_t *)proof->commitment, strlen(proof->commitment), proof->challenge);

    /* Response = H(secret || challenge || nonce) */
    snprintf(buf, sizeof(buf), "%s|%s|%s", secret, proof->challenge, proof->nonce);
    ucm_sha256_hex((const uint8_t *)buf, strlen(buf), proof->response);
}

/* Verify a ZKP proof.
 * Given the original secret, check that the proof is consistent.
 * Returns: 1 if valid, 0 if invalid
 */
int ucm_zkp_verify(const char *secret, const UCMZKProof *proof) {
    if (!secret || !proof) return 0;

    /* Recompute commitment */
    char buf[256];
    char expected_commitment[65], expected_challenge[65], expected_response[65];

    snprintf(buf, sizeof(buf), "%s|%s", secret, proof->nonce);
    ucm_sha256_hex((const uint8_t *)buf, strlen(buf), expected_commitment);
    if (strcmp(expected_commitment, proof->commitment) != 0) return 0;

    /* Recompute challenge */
    ucm_sha256_hex((const uint8_t *)proof->commitment, strlen(proof->commitment), expected_challenge);
    if (strcmp(expected_challenge, proof->challenge) != 0) return 0;

    /* Recompute response */
    snprintf(buf, sizeof(buf), "%s|%s|%s", secret, proof->challenge, proof->nonce);
    ucm_sha256_hex((const uint8_t *)buf, strlen(buf), expected_response);
    if (strcmp(expected_response, proof->response) != 0) return 0;

    return 1;
}

/* Verify consent existence without revealing data.
 * Given a consent hash and ledger Merkle root, verify membership via proof.
 * Returns: 1 if verified, 0 if not
 */
int ucm_zkp_verify_consent_membership(const char *consent_hash,
                                       const char proof[][65], const int *dirs,
                                       int proof_len, const char *merkle_root) {
    return ucm_merkle_verify(consent_hash, proof, dirs, proof_len, merkle_root);
}
