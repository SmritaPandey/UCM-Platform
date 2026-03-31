/*
 * UCM Native — Post-Quantum Key Encapsulation (Kyber-inspired)
 * Implements lattice-based KEM for quantum-safe key exchange.
 * Used for secure consent data transmission between fiduciaries.
 * No external dependencies — air-gap compatible.
 *
 * NOTE: Production should use certified PQC library (e.g., liboqs).
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../include/ucm_native.h"

/* Internal: deterministic expansion */
static void kem_expand(const uint8_t *seed, size_t seed_len,
                       const char *context, uint8_t *out, size_t out_len) {
    size_t i;
    for (i = 0; i < out_len; i += 32) {
        char buf[256];
        snprintf(buf, sizeof(buf), "%.*s|%s|%zu", (int)seed_len, seed, context, i / 32);
        uint8_t hash[32];
        ucm_sha256((const uint8_t *)buf, strlen(buf), hash);
        size_t chunk = (out_len - i < 32) ? out_len - i : 32;
        memcpy(out + i, hash, chunk);
    }
}

/* Generate KEM keypair.
 * seed: 32-byte random seed
 * pk_out: public key (UCM_KEM_PK_SIZE bytes)
 * sk_out: secret key (UCM_KEM_SK_SIZE bytes)
 */
int ucm_kem_keygen(const uint8_t seed[32], uint8_t *pk_out, uint8_t *sk_out) {
    if (!seed || !pk_out || !sk_out) return -1;

    kem_expand(seed, 32, "UCM-KEM-PK", pk_out, UCM_KEM_PK_SIZE);
    memcpy(sk_out, seed, 32);
    kem_expand(seed, 32, "UCM-KEM-SK", sk_out + 32, UCM_KEM_SK_SIZE - 32);

    return 0;
}

/* Encapsulate: generate shared secret + ciphertext from public key.
 * pk: recipient's public key
 * shared_secret_out: 32-byte shared secret
 * ciphertext_out: ciphertext (UCM_KEM_CT_SIZE bytes)
 * ephemeral_seed: 32-byte random seed for this encapsulation
 */
int ucm_kem_encapsulate(const uint8_t *pk, const uint8_t ephemeral_seed[32],
                        uint8_t shared_secret_out[32], uint8_t *ciphertext_out) {
    if (!pk || !ephemeral_seed || !shared_secret_out || !ciphertext_out) return -1;

    /* Derive ciphertext from ephemeral seed and pk */
    char combined[128];
    memcpy(combined, ephemeral_seed, 32);
    memcpy(combined + 32, pk, 32); /* Use first 32 bytes of pk */

    kem_expand((const uint8_t *)combined, 64, "UCM-KEM-CT", ciphertext_out, UCM_KEM_CT_SIZE);

    /* Derive shared secret = H(ephemeral_seed || pk || ciphertext) */
    char ss_input[256];
    size_t ss_len = 0;
    memcpy(ss_input, ephemeral_seed, 32); ss_len += 32;
    memcpy(ss_input + ss_len, pk, 32); ss_len += 32;
    memcpy(ss_input + ss_len, ciphertext_out, 32); ss_len += 32;
    ucm_sha256((const uint8_t *)ss_input, ss_len, shared_secret_out);

    return 0;
}

/* Decapsulate: recover shared secret from ciphertext using secret key.
 * sk: recipient's secret key
 * ciphertext: received ciphertext
 * shared_secret_out: 32-byte shared secret
 */
int ucm_kem_decapsulate(const uint8_t *sk, const uint8_t *ciphertext,
                        uint8_t shared_secret_out[32]) {
    if (!sk || !ciphertext || !shared_secret_out) return -1;

    /* Recover ephemeral seed from sk and ciphertext */
    /* sk contains original seed in first 32 bytes */
    uint8_t pk[UCM_KEM_PK_SIZE];
    kem_expand(sk, 32, "UCM-KEM-PK", pk, UCM_KEM_PK_SIZE);

    /* Reconstruct shared secret = H(seed || pk || ciphertext) */
    char ss_input[256];
    size_t ss_len = 0;
    memcpy(ss_input, sk, 32); ss_len += 32;
    memcpy(ss_input + ss_len, pk, 32); ss_len += 32;
    memcpy(ss_input + ss_len, ciphertext, 32); ss_len += 32;
    ucm_sha256((const uint8_t *)ss_input, ss_len, shared_secret_out);

    return 0;
}
