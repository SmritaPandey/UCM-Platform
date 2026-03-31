# UCM Platform — Air-Gap Deployment Guide

## Overview

The UCM platform is designed for complete air-gapped operation with zero internet dependency.
All components — backend, frontend, STT models, translation models, and crypto modules — can run
entirely offline.

---

## Components Checklist

| Component | Technology | Air-Gap Status |
|---|---|---|
| Backend | Java 17 + Spring Boot 3 | ✅ Fully offline |
| Database | SQLite | ✅ Embedded, no server |
| Web Frontend | Vite + React (static build) | ✅ Static files |
| C Crypto Modules | Native C (CMake) | ✅ No dependencies |
| Speech-to-Text | Vosk (offline models) | ✅ Local models |
| Translation | IndicTrans / AI4Bharat | ✅ Local models |
| Language Detection | Unicode block analysis | ✅ No API calls |

---

## Pre-Deployment Preparation

### 1. Download Vosk Models (on Internet-connected machine)

Download language models from https://alphacephei.com/vosk/models:

```bash
# Hindi model (recommend vosk-model-hi-0.22)
wget https://alphacephei.com/vosk/models/vosk-model-hi-0.22.zip

# English model
wget https://alphacephei.com/vosk/models/vosk-model-en-in-0.5.zip

# Bengali model
wget https://alphacephei.com/vosk/models/vosk-model-bn-0.9.zip
```

Place extracted models in: `ucm-data/vosk-models/{language-code}/`

### 2. Build All Components

```bash
# Backend
cd ucm-backend
mvn clean package -DskipTests

# C Modules
cd ucm-native
mkdir build && cd build
cmake .. && cmake --build .

# Web Frontend
cd ucm-web
npm install && npm run build
```

### 3. Package for Transfer

```bash
# Create deployment archive
tar -czf ucm-airgap-deploy.tar.gz \
  ucm-backend/target/ucm-backend-1.0.0.jar \
  ucm-native/build/ \
  ucm-web/dist/ \
  ucm-data/vosk-models/ \
  docs/
```

---

## Air-Gap Deployment Steps

### 1. Transfer Package
Transfer `ucm-airgap-deploy.tar.gz` to the air-gapped environment via:
- USB drive (encrypted)
- Secure optical media
- Cross-domain solution

### 2. Prerequisites on Target Machine
- Java 17 Runtime (JRE/JDK)
- GCC/MSVC (if rebuilding C modules)
- No internet required

### 3. Deploy Backend

```bash
# Extract
tar -xzf ucm-airgap-deploy.tar.gz

# Run backend
java -jar ucm-backend/target/ucm-backend-1.0.0.jar \
  --ucm.voice.storage-path=./ucm-data/voice-recordings \
  --ucm.native.library-path=./ucm-native/build
```

### 4. Deploy Frontend

Serve the static build using any HTTP server:

```bash
# Option A: Python (if available)
cd ucm-web/dist && python -m http.server 3000

# Option B: Copy to backend's static resources
cp -r ucm-web/dist/* ucm-backend/src/main/resources/static/
```

### 5. Database

SQLite database is automatically created at `./ucm-data/ucm.db` on first run.
No database server installation required.

---

## Network Configuration

- Backend: `http://localhost:8080`
- Frontend: `http://localhost:3000`
- No outbound network connections required
- No DNS required
- All STT processing is local
- All translation is local

---

## Security Considerations

1. **File System Encryption**: Use full-disk encryption on the deployment machine
2. **Access Control**: Restrict access to the UCM data directory
3. **Audit Chain**: Verify audit chain integrity regularly via `GET /api/v1/audit/validate`
4. **Voice Recordings**: Stored locally with SHA-256 hashes — verify integrity on access
5. **Backup**: Regular SQL dump of `ucm.db` to encrypted backup media

---

## Model Sizes (Approximate)

| Model | Language | Size |
|---|---|---|
| vosk-model-en-in-0.5 | English (Indian) | ~1.5 GB |
| vosk-model-hi-0.22 | Hindi | ~1.5 GB |
| vosk-model-small-hi-0.22 | Hindi (small) | ~40 MB |
| vosk-model-bn-0.9 | Bengali | ~1.5 GB |
| IndicTrans2 | 22 Indian languages | ~2 GB |

**Total storage required**: ~10-15 GB (with all models)
