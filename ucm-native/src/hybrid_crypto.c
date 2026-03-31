/*
 * UCM Native — Hybrid Crypto Module
 * Combines classical SHA-256 with PQC for transition-safe security.
 * Dual-signing: classical hash + PQC signature.
 * Dual-KEM: classical key + PQC encapsulation.
 * No external dependencies — air-gap compatible.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../include/ucm_native.h"

/* Hybrid signature: SHA-256 hash + PQC signature.
 * Produces both a classical hash and a PQC signature for the same data.
 */
int ucm_hybrid_sign(const uint8_t *data, size_t data_len,
                    const uint8_t *pqc_sk,
                    UCMHybridSignature *sig_out) {
    if (!data || !pqc_sk || !sig_out) return -1;

    /* Classical: SHA-256 hash */
    ucm_sha256_hex(data, data_len, sig_out->classical_hash);

    /* PQC: Dilithium signature */
    int ret = ucm_pqc_sign(data, data_len, pqc_sk, sig_out->pqc_signature);
    if (ret != 0) return ret;

    sig_out->scheme_id = UCM_HYBRID_SHA256_DILITHIUM;
    return 0;
}

/* Hybrid verification: both classical and PQC must pass.
 * Returns: 1 if both valid, 0 if either fails
 */
int ucm_hybrid_verify(const uint8_t *data, size_t data_len,
                      const uint8_t *pqc_pk,
                      const UCMHybridSignature *sig) {
    if (!data || !pqc_pk || !sig) return 0;

    /* Verify classical hash */
    char computed_hash[65];
    ucm_sha256_hex(data, data_len, computed_hash);
    if (strcmp(computed_hash, sig->classical_hash) != 0) return 0;

    /* Verify PQC signature */
    if (!ucm_pqc_verify(data, data_len, pqc_pk, sig->pqc_signature)) return 0;

    return 1;
}

/* Hybrid key exchange: combine classical hash-based key with PQC KEM.
 * Produces a shared secret that is secure as long as EITHER scheme holds.
 */
int ucm_hybrid_key_exchange(const uint8_t *classical_secret, size_t classical_len,
                            const uint8_t *pqc_shared_secret,
                            uint8_t combined_secret[32]) {
    if (!classical_secret || !pqc_shared_secret || !combined_secret) return -1;

    /* Combine: H(classical_key || pqc_shared_secret) */
    uint8_t classical_hash[32];
    ucm_sha256(classical_secret, classical_len, classical_hash);

    char combined[64];
    memcpy(combined, classical_hash, 32);
    memcpy(combined + 32, pqc_shared_secret, 32);

    ucm_sha256((const uint8_t *)combined, 64, combined_secret);
    return 0;
}

/* Get crypto scheme info string */
const char* ucm_crypto_scheme_name(int scheme_id) {
    switch (scheme_id) {
        case UCM_HYBRID_SHA256_DILITHIUM: return "SHA-256 + CRYSTALS-Dilithium (Hybrid PQC)";
        case UCM_SCHEME_SHA256:           return "SHA-256 (Classical)";
        case UCM_SCHEME_PQC_DILITHIUM:    return "CRYSTALS-Dilithium (PQC)";
        case UCM_SCHEME_PQC_KYBER:        return "CRYSTALS-Kyber KEM (PQC)";
        default:                          return "Unknown";
    }
}
