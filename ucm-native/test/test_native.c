/*
 * UCM Native — Test Suite
 * Validates hashing, tokenization, masking, and audit chain modules.
 */

#include <stdio.h>
#include <string.h>
#include <assert.h>
#include "../include/ucm_native.h"

static int tests_passed = 0;
static int tests_failed = 0;

#define TEST(name) printf("  [TEST] %s ... ", name);
#define PASS() do { printf("PASSED\n"); tests_passed++; } while(0)
#define FAIL(msg) do { printf("FAILED: %s\n", msg); tests_failed++; } while(0)

void test_sha256(void) {
    printf("\n=== SHA-256 Hashing Tests ===\n");

    /* Test 1: Empty string */
    TEST("empty string hash");
    char hex[65];
    ucm_sha256_hex((const uint8_t *)"", 0, hex);
    if (strcmp(hex, "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855") == 0) {
        PASS();
    } else {
        FAIL("wrong hash for empty string");
    }

    /* Test 2: Known input */
    TEST("'hello' hash");
    ucm_sha256_hex((const uint8_t *)"hello", 5, hex);
    if (strcmp(hex, "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824") == 0) {
        PASS();
    } else {
        FAIL("wrong hash for 'hello'");
    }

    /* Test 3: Consent text hashing */
    TEST("consent text hash");
    const char *consent = "I consent to processing of my personal data for KYC purposes";
    ucm_sha256_hex((const uint8_t *)consent, strlen(consent), hex);
    if (strlen(hex) == 64) {
        PASS();
    } else {
        FAIL("hash length incorrect");
    }
}

void test_tokenization(void) {
    printf("\n=== Tokenization Tests ===\n");

    /* Test 1: Roundtrip */
    TEST("tokenize + detokenize roundtrip");
    const char *input = "John Doe";
    const char *key = "UCM_SECRET_KEY_2024";
    char token[256], recovered[256];

    ucm_tokenize(input, key, token, sizeof(token));
    ucm_detokenize(token, key, recovered, sizeof(recovered));

    if (strcmp(input, recovered) == 0) {
        PASS();
    } else {
        FAIL("detokenized does not match original");
    }

    /* Test 2: Aadhaar tokenization */
    TEST("aadhaar tokenize roundtrip");
    const char *aadhaar = "123456789012";
    ucm_tokenize(aadhaar, key, token, sizeof(token));
    ucm_detokenize(token, key, recovered, sizeof(recovered));

    if (strcmp(aadhaar, recovered) == 0) {
        PASS();
    } else {
        FAIL("aadhaar detokenization failed");
    }
}

void test_masking(void) {
    printf("\n=== Data Masking Tests ===\n");

    char masked[64];

    /* Test 1: Aadhaar masking */
    TEST("aadhaar masking");
    ucm_mask_aadhaar("123456789012", masked, sizeof(masked));
    if (strcmp(masked, "XXXX-XXXX-9012") == 0) {
        PASS();
    } else {
        FAIL(masked);
    }

    /* Test 2: Phone masking */
    TEST("phone masking");
    ucm_mask_phone("9876543210", masked, sizeof(masked));
    if (strstr(masked, "3210") != NULL) {
        PASS();
    } else {
        FAIL(masked);
    }

    /* Test 3: PAN masking */
    TEST("PAN masking");
    ucm_mask_pan("ABCDE1234F", masked, sizeof(masked));
    printf("(got: %s) ", masked);
    if (strlen(masked) > 0) {
        PASS();
    } else {
        FAIL("empty mask");
    }
}

void test_audit_chain(void) {
    printf("\n=== Audit Chain Tests ===\n");

    /* Test 1: Single entry chain */
    TEST("single entry audit chain");
    UCMAuditEntry entry;
    strcpy(entry.event_id, "evt-001");
    strcpy(entry.entity_type, "CONSENT");
    strcpy(entry.entity_id, "c-001");
    strcpy(entry.action, "CREATED");
    strcpy(entry.timestamp, "2024-01-01T00:00:00");
    strcpy(entry.previous_hash, "GENESIS");

    ucm_audit_chain_hash(&entry, "GENESIS", entry.hash);

    if (strlen(entry.hash) == 64) {
        PASS();
    } else {
        FAIL("hash length incorrect");
    }

    /* Test 2: Chain verification */
    TEST("chain verification");
    UCMAuditEntry chain[2];

    /* Entry 1 */
    strcpy(chain[0].event_id, "evt-001");
    strcpy(chain[0].entity_type, "CONSENT");
    strcpy(chain[0].entity_id, "c-001");
    strcpy(chain[0].action, "CREATED");
    strcpy(chain[0].timestamp, "2024-01-01T00:00:00");
    strcpy(chain[0].previous_hash, "GENESIS");
    ucm_audit_chain_hash(&chain[0], "GENESIS", chain[0].hash);

    /* Entry 2 */
    strcpy(chain[1].event_id, "evt-002");
    strcpy(chain[1].entity_type, "CONSENT");
    strcpy(chain[1].entity_id, "c-001");
    strcpy(chain[1].action, "GRANTED");
    strcpy(chain[1].timestamp, "2024-01-01T00:01:00");
    strcpy(chain[1].previous_hash, chain[0].hash);
    ucm_audit_chain_hash(&chain[1], chain[0].hash, chain[1].hash);

    if (ucm_audit_chain_verify(chain, 2)) {
        PASS();
    } else {
        FAIL("valid chain reported as invalid");
    }

    /* Test 3: Tampered chain detection */
    TEST("tamper detection");
    chain[0].action[0] = 'X'; /* Tamper with data */
    if (!ucm_audit_chain_verify(chain, 2)) {
        PASS();
    } else {
        FAIL("tampered chain not detected");
    }
}

int main(void) {
    printf("========================================\n");
    printf("UCM Native Module Test Suite\n");
    printf("========================================\n");

    test_sha256();
    test_tokenization();
    test_masking();
    test_audit_chain();

    printf("\n========================================\n");
    printf("Results: %d passed, %d failed\n", tests_passed, tests_failed);
    printf("========================================\n");

    return tests_failed > 0 ? 1 : 0;
}
