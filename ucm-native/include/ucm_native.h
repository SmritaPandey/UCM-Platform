/*
 * UCM Native Crypto Module — Hashing
 * SHA-256 implementation for consent artifacts and voice recordings
 * 
 * DPDP Act 2023 Compliant — tamper-evident hashing
 */

#ifndef UCM_NATIVE_H
#define UCM_NATIVE_H

#include <stdint.h>
#include <stddef.h>

/* ===== Hashing ===== */
void ucm_sha256(const uint8_t *data, size_t len, uint8_t out[32]);
void ucm_sha256_hex(const uint8_t *data, size_t len, char out[65]);
int  ucm_hash_file(const char *filepath, char out[65]);

/* ===== Tokenization ===== */
void ucm_tokenize(const char *input, const char *key, char *output, size_t output_len);
void ucm_detokenize(const char *token, const char *key, char *output, size_t output_len);

/* ===== Data Masking ===== */
void ucm_mask_email(const char *email, char *masked, size_t masked_len);
void ucm_mask_phone(const char *phone, char *masked, size_t masked_len);
void ucm_mask_aadhaar(const char *aadhaar, char *masked, size_t masked_len);
void ucm_mask_pan(const char *pan, char *masked, size_t masked_len);
void ucm_mask_generic(const char *data, int visible_chars, char *masked, size_t masked_len);

/* ===== Audit Chain ===== */
typedef struct {
    char event_id[64];
    char entity_type[32];
    char entity_id[64];
    char action[32];
    char timestamp[32];
    char hash[65];
    char previous_hash[65];
} UCMAuditEntry;

void ucm_audit_chain_hash(const UCMAuditEntry *entry, const char *previous_hash, char out[65]);
int  ucm_audit_chain_verify(const UCMAuditEntry *entries, size_t count);

/* ===== Merkle Tree (CLN) ===== */
int  ucm_merkle_build(const char leaves[][65], size_t count, char root_out[65],
                      char tree_out[][65], size_t *tree_size);
int  ucm_merkle_proof(const char leaves[][65], size_t count, size_t leaf_index,
                      char proof_out[][65], int *proof_dirs);
int  ucm_merkle_verify(const char *leaf_hash, const char proof[][65],
                       const int *proof_dirs, int proof_len, const char *expected_root);

/* ===== Consent Ledger Chain ===== */
typedef struct {
    char     block_id[64];
    char     prev_hash[65];
    char     merkle_root[65];
    char     hash[65];
    char     timestamp[32];
    uint32_t nonce;
    uint32_t entry_count;
} UCMLedgerBlock;

typedef struct {
    char consent_id[64];
    char principal_id[64];
    char fiduciary_id[64];
    char action[32];
    char timestamp[32];
    char data_hash[65];
} UCMConsentEntry;

void ucm_ledger_block_hash(const UCMLedgerBlock *block, char out[65]);
int  ucm_ledger_chain_verify(const UCMLedgerBlock *blocks, size_t count);
void ucm_consent_entry_hash(const UCMConsentEntry *entry, char out[65]);
int  ucm_ledger_create_block(UCMLedgerBlock *block, const UCMConsentEntry *entries, size_t entry_count);

/* ===== Zero-Knowledge Proofs ===== */
typedef struct {
    char commitment[65];
    char challenge[65];
    char response[65];
    char nonce[64];
} UCMZKProof;

void ucm_zkp_commit(const char *secret, UCMZKProof *proof);
int  ucm_zkp_verify(const char *secret, const UCMZKProof *proof);
int  ucm_zkp_verify_consent_membership(const char *consent_hash,
                                        const char proof[][65], const int *dirs,
                                        int proof_len, const char *merkle_root);

/* ===== PQC Digital Signatures (Dilithium-inspired) ===== */
#define UCM_PQC_PK_SIZE   128
#define UCM_PQC_SK_SIZE   160
#define UCM_PQC_SIG_SIZE  128

int  ucm_pqc_keygen(const uint8_t seed[32], uint8_t *pk_out, uint8_t *sk_out);
int  ucm_pqc_sign(const uint8_t *msg, size_t msg_len, const uint8_t *sk, uint8_t *sig_out);
int  ucm_pqc_verify(const uint8_t *msg, size_t msg_len, const uint8_t *pk, const uint8_t *sig);
int  ucm_pqc_sign_hex(const char *hex_data, const uint8_t *sk, char *sig_hex_out);

/* ===== PQC Key Encapsulation (Kyber-inspired) ===== */
#define UCM_KEM_PK_SIZE   128
#define UCM_KEM_SK_SIZE   160
#define UCM_KEM_CT_SIZE   128

int  ucm_kem_keygen(const uint8_t seed[32], uint8_t *pk_out, uint8_t *sk_out);
int  ucm_kem_encapsulate(const uint8_t *pk, const uint8_t ephemeral_seed[32],
                         uint8_t shared_secret_out[32], uint8_t *ciphertext_out);
int  ucm_kem_decapsulate(const uint8_t *sk, const uint8_t *ciphertext,
                         uint8_t shared_secret_out[32]);

/* ===== Hybrid Crypto (Classical + PQC) ===== */
#define UCM_HYBRID_SHA256_DILITHIUM  1
#define UCM_SCHEME_SHA256            2
#define UCM_SCHEME_PQC_DILITHIUM     3
#define UCM_SCHEME_PQC_KYBER         4

typedef struct {
    int     scheme_id;
    char    classical_hash[65];
    uint8_t pqc_signature[UCM_PQC_SIG_SIZE];
} UCMHybridSignature;

int  ucm_hybrid_sign(const uint8_t *data, size_t data_len, const uint8_t *pqc_sk,
                     UCMHybridSignature *sig_out);
int  ucm_hybrid_verify(const uint8_t *data, size_t data_len, const uint8_t *pqc_pk,
                       const UCMHybridSignature *sig);
int  ucm_hybrid_key_exchange(const uint8_t *classical_secret, size_t classical_len,
                             const uint8_t *pqc_shared_secret, uint8_t combined_secret[32]);
const char* ucm_crypto_scheme_name(int scheme_id);

#endif /* UCM_NATIVE_H */
