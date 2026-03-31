/*
 * UCM Native — Audit Chain Module
 * Creates hash-linked audit entries (blockchain-style tamper-evident chain).
 */

#include <stdio.h>
#include <string.h>
#include "../include/ucm_native.h"

void ucm_audit_chain_hash(const UCMAuditEntry *entry, const char *previous_hash, char out[65]) {
    if (!entry || !previous_hash || !out) return;

    /* Build payload: event_id|entity_type|entity_id|action|timestamp|previous_hash */
    char payload[512];
    snprintf(payload, sizeof(payload), "%s|%s|%s|%s|%s|%s",
             entry->event_id, entry->entity_type, entry->entity_id,
             entry->action, entry->timestamp, previous_hash);

    ucm_sha256_hex((const uint8_t *)payload, strlen(payload), out);
}

int ucm_audit_chain_verify(const UCMAuditEntry *entries, size_t count) {
    if (!entries || count == 0) return 1; /* Empty chain is valid */

    char computed_hash[65];
    const char *expected_prev = "GENESIS";
    size_t i;

    for (i = 0; i < count; i++) {
        /* Check previous hash matches */
        if (strcmp(entries[i].previous_hash, expected_prev) != 0) {
            return 0; /* Chain broken */
        }

        /* Compute hash and verify */
        ucm_audit_chain_hash(&entries[i], expected_prev, computed_hash);
        if (strcmp(computed_hash, entries[i].hash) != 0) {
            return 0; /* Hash mismatch — tampered */
        }

        expected_prev = entries[i].hash;
    }

    return 1; /* Chain valid */
}
