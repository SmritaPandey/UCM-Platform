/*
 * UCM Native — Tokenization Module
 * XOR-based reversible tokenization for PII data.
 * Air-gap compatible — no external dependencies.
 */

#include <stdio.h>
#include <string.h>
#include <stdlib.h>
#include "../include/ucm_native.h"

/*
 * Tokenize sensitive data using XOR cipher with a key.
 * Output is hex-encoded for safe storage.
 */
void ucm_tokenize(const char *input, const char *key, char *output, size_t output_len) {
    if (!input || !key || !output || output_len == 0) return;

    size_t in_len = strlen(input);
    size_t key_len = strlen(key);
    if (key_len == 0) return;

    /* Ensure output buffer is large enough (2 hex chars per byte + null) */
    if (output_len < in_len * 2 + 1) return;

    size_t i;
    for (i = 0; i < in_len; i++) {
        unsigned char xored = (unsigned char)input[i] ^ (unsigned char)key[i % key_len];
        sprintf(output + i * 2, "%02x", xored);
    }
    output[in_len * 2] = '\0';
}

/*
 * Detokenize: reverse the XOR operation.
 * Input is hex-encoded token string.
 */
void ucm_detokenize(const char *token, const char *key, char *output, size_t output_len) {
    if (!token || !key || !output || output_len == 0) return;

    size_t tok_len = strlen(token);
    size_t key_len = strlen(key);
    size_t data_len = tok_len / 2;

    if (key_len == 0 || output_len < data_len + 1) return;

    size_t i;
    for (i = 0; i < data_len; i++) {
        unsigned int byte_val;
        sscanf(token + i * 2, "%2x", &byte_val);
        output[i] = (char)((unsigned char)byte_val ^ (unsigned char)key[i % key_len]);
    }
    output[data_len] = '\0';
}
