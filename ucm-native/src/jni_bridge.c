/*
 * UCM Native — JNI Bridge
 * Java Native Interface exports for calling C modules from Spring Boot.
 * 
 * Compile: generates ucm_native.dll (Windows) or libucm_native.so (Linux)
 */

#include <jni.h>
#include <string.h>
#include <stdlib.h>
#include "../include/ucm_native.h"

/* === Hashing JNI === */

JNIEXPORT jstring JNICALL Java_com_ucm_native_NativeModules_sha256(
        JNIEnv *env, jclass cls, jbyteArray data) {
    jsize len = (*env)->GetArrayLength(env, data);
    jbyte *bytes = (*env)->GetByteArrayElements(env, data, NULL);

    char hex[65];
    ucm_sha256_hex((const uint8_t *)bytes, (size_t)len, hex);

    (*env)->ReleaseByteArrayElements(env, data, bytes, 0);
    return (*env)->NewStringUTF(env, hex);
}

JNIEXPORT jstring JNICALL Java_com_ucm_native_NativeModules_hashFile(
        JNIEnv *env, jclass cls, jstring filepath) {
    const char *path = (*env)->GetStringUTFChars(env, filepath, NULL);

    char hex[65];
    int result = ucm_hash_file(path, hex);

    (*env)->ReleaseStringUTFChars(env, filepath, path);

    if (result != 0) {
        return (*env)->NewStringUTF(env, "ERROR");
    }
    return (*env)->NewStringUTF(env, hex);
}

/* === Tokenization JNI === */

JNIEXPORT jstring JNICALL Java_com_ucm_native_NativeModules_tokenize(
        JNIEnv *env, jclass cls, jstring input, jstring key) {
    const char *in_str = (*env)->GetStringUTFChars(env, input, NULL);
    const char *key_str = (*env)->GetStringUTFChars(env, key, NULL);

    size_t out_len = strlen(in_str) * 2 + 1;
    char *output = (char *)malloc(out_len);
    output[0] = '\0';

    ucm_tokenize(in_str, key_str, output, out_len);

    jstring result = (*env)->NewStringUTF(env, output);

    free(output);
    (*env)->ReleaseStringUTFChars(env, input, in_str);
    (*env)->ReleaseStringUTFChars(env, key, key_str);

    return result;
}

JNIEXPORT jstring JNICALL Java_com_ucm_native_NativeModules_detokenize(
        JNIEnv *env, jclass cls, jstring token, jstring key) {
    const char *tok_str = (*env)->GetStringUTFChars(env, token, NULL);
    const char *key_str = (*env)->GetStringUTFChars(env, key, NULL);

    size_t data_len = strlen(tok_str) / 2 + 1;
    char *output = (char *)malloc(data_len);
    output[0] = '\0';

    ucm_detokenize(tok_str, key_str, output, data_len);

    jstring result = (*env)->NewStringUTF(env, output);

    free(output);
    (*env)->ReleaseStringUTFChars(env, token, tok_str);
    (*env)->ReleaseStringUTFChars(env, key, key_str);

    return result;
}

/* === Masking JNI === */

JNIEXPORT jstring JNICALL Java_com_ucm_native_NativeModules_maskAadhaar(
        JNIEnv *env, jclass cls, jstring aadhaar) {
    const char *str = (*env)->GetStringUTFChars(env, aadhaar, NULL);

    char masked[32];
    ucm_mask_aadhaar(str, masked, sizeof(masked));

    (*env)->ReleaseStringUTFChars(env, aadhaar, str);
    return (*env)->NewStringUTF(env, masked);
}

JNIEXPORT jstring JNICALL Java_com_ucm_native_NativeModules_maskPan(
        JNIEnv *env, jclass cls, jstring pan) {
    const char *str = (*env)->GetStringUTFChars(env, pan, NULL);

    char masked[16];
    ucm_mask_pan(str, masked, sizeof(masked));

    (*env)->ReleaseStringUTFChars(env, pan, str);
    return (*env)->NewStringUTF(env, masked);
}

JNIEXPORT jstring JNICALL Java_com_ucm_native_NativeModules_maskPhone(
        JNIEnv *env, jclass cls, jstring phone) {
    const char *str = (*env)->GetStringUTFChars(env, phone, NULL);

    char masked[32];
    ucm_mask_phone(str, masked, sizeof(masked));

    (*env)->ReleaseStringUTFChars(env, phone, str);
    return (*env)->NewStringUTF(env, masked);
}

JNIEXPORT jstring JNICALL Java_com_ucm_native_NativeModules_maskEmail(
        JNIEnv *env, jclass cls, jstring email) {
    const char *str = (*env)->GetStringUTFChars(env, email, NULL);

    char masked[128];
    ucm_mask_email(str, masked, sizeof(masked));

    (*env)->ReleaseStringUTFChars(env, email, str);
    return (*env)->NewStringUTF(env, masked);
}
