cmake_minimum_required(VERSION 3.16)
project(ucm_native C)

set(CMAKE_C_STANDARD 11)

# Output all binaries to the same directory
set(CMAKE_RUNTIME_OUTPUT_DIRECTORY ${CMAKE_BINARY_DIR}/bin)
set(CMAKE_LIBRARY_OUTPUT_DIRECTORY ${CMAKE_BINARY_DIR}/bin)

# Find JNI
find_package(JNI)
if(JNI_FOUND)
    include_directories(${JNI_INCLUDE_DIRS})
    message(STATUS "JNI found: ${JNI_INCLUDE_DIRS}")
else()
    message(WARNING "JNI not found — building without JNI bridge")
endif()

# Include headers
include_directories(${CMAKE_SOURCE_DIR}/include)

# Core static library for testing (no DLL dependency)
add_library(ucm_native_core STATIC
    src/hashing.c
    src/tokenization.c
    src/masking.c
    src/audit_chain.c
)

# Shared library for production/JNI use
add_library(ucm_native_shared SHARED
    src/hashing.c
    src/tokenization.c
    src/masking.c
    src/audit_chain.c
)
set_target_properties(ucm_native_shared PROPERTIES OUTPUT_NAME ucm_native_core)

# Full library with JNI bridge (if JNI found)
if(JNI_FOUND)
    add_library(ucm_native SHARED
        src/hashing.c
        src/tokenization.c
        src/masking.c
        src/audit_chain.c
        src/jni_bridge.c
    )
    target_include_directories(ucm_native PRIVATE ${JNI_INCLUDE_DIRS})
endif()

# Test executable — links statically against core
add_executable(ucm_native_test test/test_native.c)
target_link_libraries(ucm_native_test ucm_native_core)

# Installation
install(TARGETS ucm_native_core ucm_native_shared DESTINATION lib)
if(JNI_FOUND)
    install(TARGETS ucm_native DESTINATION lib)
endif()
install(FILES include/ucm_native.h DESTINATION include)
