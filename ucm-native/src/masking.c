/*
 * UCM Native — Data Masking Module
 * Masks PII data for display purposes (e.g., XXXX-XXXX-1234).
 * Supports Aadhaar, PAN, email, phone, and generic masking.
 */

#include <stdio.h>
#include <string.h>
#include "../include/ucm_native.h"

void ucm_mask_email(const char *email, char *masked, size_t masked_len) {
    if (!email || !masked || masked_len == 0) return;

    const char *at = strchr(email, '@');
    if (!at) {
        ucm_mask_generic(email, 2, masked, masked_len);
        return;
    }

    size_t local_len = (size_t)(at - email);
    size_t total_len = strlen(email);

    if (total_len >= masked_len) {
        strncpy(masked, email, masked_len - 1);
        masked[masked_len - 1] = '\0';
        return;
    }

    /* Show first char and last char of local part, mask rest */
    size_t i;
    masked[0] = email[0];
    for (i = 1; i < local_len - 1 && i < masked_len - 1; i++) {
        masked[i] = '*';
    }
    /* Copy from last char of local part to end */
    if (local_len > 1) {
        size_t pos = local_len - 1;
        size_t remaining = total_len - pos;
        if (pos + remaining < masked_len) {
            memcpy(masked + i, email + pos, remaining);
            masked[i + remaining] = '\0';
        }
    } else {
        strcpy(masked + i, at);
    }
}

void ucm_mask_phone(const char *phone, char *masked, size_t masked_len) {
    if (!phone || !masked || masked_len == 0) return;

    size_t len = strlen(phone);
    if (len <= 4) {
        ucm_mask_generic(phone, 2, masked, masked_len);
        return;
    }

    /* Show last 4 digits, mask rest */
    size_t i;
    for (i = 0; i < len - 4 && i < masked_len - 1; i++) {
        masked[i] = 'X';
    }
    size_t remaining = len - (len - 4);
    if (i + remaining < masked_len) {
        memcpy(masked + i, phone + len - 4, 4);
        masked[i + 4] = '\0';
    }
}

void ucm_mask_aadhaar(const char *aadhaar, char *masked, size_t masked_len) {
    if (!aadhaar || !masked || masked_len == 0) return;

    size_t len = strlen(aadhaar);
    if (len < 12 || masked_len < 15) {
        ucm_mask_generic(aadhaar, 4, masked, masked_len);
        return;
    }

    /* Format: XXXX-XXXX-1234 */
    snprintf(masked, masked_len, "XXXX-XXXX-%c%c%c%c",
             aadhaar[len-4], aadhaar[len-3], aadhaar[len-2], aadhaar[len-1]);
}

void ucm_mask_pan(const char *pan, char *masked, size_t masked_len) {
    if (!pan || !masked || masked_len == 0) return;

    size_t len = strlen(pan);
    if (len < 10 || masked_len < 11) {
        ucm_mask_generic(pan, 4, masked, masked_len);
        return;
    }

    /* Format: ABCXX1234Z → show first 3 and last 1, mask middle */
    snprintf(masked, masked_len, "%c%c%cXX%c%c%c%c%c",
             pan[0], pan[1], pan[2],
             pan[5], pan[6], pan[7], pan[8], pan[9]);
}

void ucm_mask_generic(const char *data, int visible_chars, char *masked, size_t masked_len) {
    if (!data || !masked || masked_len == 0) return;

    size_t len = strlen(data);
    if ((size_t)visible_chars >= len) {
        strncpy(masked, data, masked_len - 1);
        masked[masked_len - 1] = '\0';
        return;
    }

    /* Mask everything except last `visible_chars` characters */
    size_t mask_len = len - (size_t)visible_chars;
    size_t i;
    for (i = 0; i < mask_len && i < masked_len - 1; i++) {
        masked[i] = '*';
    }
    size_t remaining = (size_t)visible_chars;
    if (i + remaining < masked_len) {
        memcpy(masked + i, data + mask_len, remaining);
        masked[i + remaining] = '\0';
    }
}
