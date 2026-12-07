<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="app/src/main/res/drawable-nodpi/ic_vault_logo_dark.png" />
  <source media="(prefers-color-scheme: light)" srcset="app/src/main/res/drawable-nodpi/ic_vault_logo_light.png" />
  <img alt="API Vault Logo" src="app/src/main/res/drawable-nodpi/ic_vault_logo_light.png" width="108" height="108" />
</picture>

# API Vault

**Offline-first, hardware-backed Android API key manager crafted with Jetpack Compose and Liquid Glass UI.**

[![Version](https://img.shields.io/badge/version-v1.0.2-7C3AED?style=flat-square)](https://github.com/vjxkulhari/api-vault/releases/tag/v1.0.2)
[![Platform](https://img.shields.io/badge/Android-8.0%2B%20(API%2026--36)-EA580C?style=flat-square)](https://developer.android.com/about/versions/oreo)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2026.03.01-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Release APK](https://img.shields.io/github/v/release/vjxkulhari/api-vault?style=flat-square&label=GitHub%20Release&color=16A34A)](https://github.com/vjxkulhari/api-vault/releases/latest)
[![License](https://img.shields.io/badge/license-MIT-blue?style=flat-square)](LICENSE)

API Vault stores developer API keys, tokens, and service endpoints in an encrypted local vault (`vault.enc`) protected by Android Keystore AES-256-GCM, optional Master PIN / Biometric authentication, and passphrase-encrypted portable backups.

</div>

---

## 02. Overview

Modern developers juggle dozens of API credentials across AI providers, cloud platforms, payment gateways, and databases. Storing those secrets in plain notes apps, unencrypted screenshots, or cloud-synced clipboards introduces unnecessary exposure.

**API Vault** solves this with a focused, native Android experience:

- **What it does**: Organizes API keys by service, label, environment (`Production`, `Staging`, `Development`, `Personal`), and category (`AI & ML`, `Cloud`, `Payments`, `DevTools`, `Database`, `Other`), encrypted locally on device.
- **Who should use it**: Mobile engineers, backend developers, AI builders, and solo founders who need fast, secure offline access to API credentials on Android.
- **What sets it apart**: Zero third-party cloud accounts, zero telemetry, AES-256-GCM storage via `AndroidKeyStore`, sensitive clipboard protection with auto-clear timers, passphrase-encrypted backups (`apikeyvault-v1`), and a custom GPU-accelerated **Liquid Glass** interface with **SF Pro Display** typography.

---

## 03. Table of Contents

- [02. Overview](#02-overview)
- [04. Core Principles](#04-core-principles)
- [05. Features](#05-features)
- [06. Screenshots and UI Preview](#06-screenshots-and-ui-preview)
- [07. Technology Stack](#07-technology-stack)
- [08. System Architecture](#08-system-architecture)
- [09. Cryptography and Data Protection](#09-cryptography-and-data-protection)
- [10. Security Model](#10-security-model)
- [11. Non-Goals](#11-non-goals)
- [12. Project Structure](#12-project-structure)
- [13. Getting Started](#13-getting-started)
- [14. Download and Installation](#14-download-and-installation)
- [15. Engineering Philosophy](#15-engineering-philosophy)
- [16. Testing and Verification](#16-testing-and-verification)
- [17. Documentation](#17-documentation)
- [18. Roadmap](#18-roadmap)
- [19. Contributing](#19-contributing)
- [20. Security Vulnerability Reporting](#20-security-vulnerability-reporting)
- [21. License](#21-license)
- [22. Developer and Credits](#22-developer-and-credits)

---

## 04. Core Principles

| Principle | Implementation in API Vault |
| :--- | :--- |
| **Offline First** | All vault reads, writes, search filtering, PIN hashing, and encryption execute 100% locally in `filesDir/vault.enc` without requiring network connectivity. |
| **Privacy First** | Zero analytics SDKs, zero crash-reporting trackers, `android:allowBackup="false"`, masked key previews, `EXTRA_IS_SENSITIVE` clipboard flags, and optional `FLAG_SECURE` screen protection. |
| **Security by Design** | Vault encryption delegates key management to `AndroidKeyStore` (`AES/GCM/NoPadding`), while portable backups and Master PINs use salted `PBKDF2WithHmacSHA256`. |
| **Data Ownership** | Users can export and restore self-contained, passphrase-encrypted JSON envelopes (`apikeyvault-v1`) to local storage or Google Drive at any time. |
| **Least Privilege** | Manifest declares only `INTERNET` (for cached service icons and optional GitHub release checks) and `POST_NOTIFICATIONS` (for GitHub update alerts on Android 13+). |
| **Minimalism** | Home cards display only essential context (platform badge, service, environment, masked key, reveal eye, copy button) while keeping edit and delete inside the detail sheet. |

---

## 05. Features

### Implemented Features

| Category | Feature | Status |
| :--- | :--- | :--- |
| **Vault Storage** | Hardware-backed AES-256-GCM encryption via `AndroidKeyStore` with atomic temp-file replacement | Implemented |
| **Vault Management** | Add, view, edit, delete, pin-to-top, search (`service`, `label`, `category`, `notes`), and environment filter pills | Implemented |
| **Key Input & Copy** | Masked key preview (`••••`), reveal toggle, one-tap copy with emerald visual confirmation, and one-tap **Paste from clipboard** in Add/Edit | Implemented |
| **Authentication** | Optional Master PIN (`PBKDF2WithHmacSHA256`), `BiometricPrompt` (strong biometrics / device credential), and background auto-lock (`ON_STOP`) | Implemented |
| **Privacy Hardening** | Clipboard auto-clear countdown (`Off`, `15s`, `30s`, `60s`), `EXTRA_IS_SENSITIVE` (API 33+), and screenshot/Recents blocking (`FLAG_SECURE`) | Implemented |
| **Backup & Restore** | Password-protected JSON export (`apikeyvault-v1`), Google Drive share intent, local SAF file picker, and Merge vs. Replace restore | Implemented |
| **Theming & UI** | Apple Liquid Glass (`RenderEffect` blur + AGSL lens shaders on API 31+/33+), Purple-Black Dark & Warm-Pearl/Dark-Orange Light themes, SF Pro Display | Implemented |
| **System Icon Sync** | `ApiVaultApplication` switches `LauncherLightAlias` / `LauncherDarkAlias` with phone system Night Mode independently of in-app theme | Implemented |
| **Platform Icons** | Local heuristic domain resolution from service name, key prefix (`sk-proj-`, `sk-ant-`, `ghp_`, `AIza`, `sk_live_`, etc.), and URL + disk icon cache | Implemented |
| **App Updates** | GitHub Releases checker (`vjxkulhari/api-vault/releases/latest`) surfacing an in-app banner and system notification when a newer tag is published | Implemented |

### In Development & Planned

- [ ] Signed release keystore configuration and `assembleRelease` R8/ProGuard verification
- [ ] Automated GitHub Actions CI workflow running unit tests and lint on pull requests
- [ ] Optional PIN brute-force rate limiting / cooldown

---

## 06. Screenshots and UI Preview

> All screenshots below were captured on an Android 16 emulator (`medium_phone`, `1080x2400`) using synthetic dummy data (`sk-proj-demo0000example1234`).

<div align="center">

| Empty State (Light) | Vault Home (Light) | Vault Home (Dark) |
| :---: | :---: | :---: |
| <img src="docs/assets/vault-empty-light.png" alt="Empty Vault Light Mode" width="240" /> | <img src="docs/assets/vault-home-light.png" alt="Vault Home Light Mode" width="240" /> | <img src="docs/assets/vault-home-dark.png" alt="Vault Home Dark Mode" width="240" /> |
| *Edge-to-edge Dark Orange navbar and single-CTA empty state* | *Masked OpenAI key with Reveal & Copy controls and environment pills* | *Purple-Black obsidian Liquid Glass theme with Dark Purple navbar* |

| Add API Key Sheet | Blurred Settings & Backup Drawer |
| :---: | :---: |
| <img src="docs/assets/vault-add-key.png" alt="Add API Key Sheet" width="240" /> | <img src="docs/assets/vault-settings-blur.png" alt="Blurred Settings Drawer" width="240" /> |
| *Quick service chips, auto icon detection, and Clipboard Paste* | *In-window frosted backdrop blur with swipe-down dismissal* |

</div>

---

## 07. Technology Stack

| Technology | Category | Purpose | Version |
| :--- | :--- | :--- | :--- |
| **Kotlin** | Language | Primary application and test language (JVM 17 toolchain) | `2.3.20` |
| **Android Gradle Plugin** | Build System | Android compilation, packaging, and Compose integration | `9.0.1` |
| **Gradle Wrapper** | Build Tool | Reproducible local/CI builds with configuration cache | `9.1.0` |
| **Jetpack Compose** | UI Toolkit | Declarative UI (`androidx.compose:compose-bom`) | `2026.03.01` |
| **Material 3** | Design System | Sheets, chips, dialogs, switches, and color tokens | Compose BOM |
| **Backdrop (`RenderEffect` / AGSL)** | Visual Effects | Custom GPU blur, vibrancy, specular highlights, and lens shaders | Custom (`ui/theme/backdrop`) |
| **AndroidX Biometric** | Security / Auth | Fingerprint / face / device credential prompt (`BiometricPrompt`) | `1.1.0` |
| **Kotlinx Serialization** | Data Format | JSON encoding/decoding for vault payload, backups, and GitHub API | `1.8.1` |
| **Kotlinx Coroutines** | Concurrency | Structured concurrency, `StateFlow`, `SharedFlow`, `Mutex` | `1.10.2` (test) |
| **AndroidX Lifecycle & Activity** | Architecture | `ViewModel`, `collectAsStateWithLifecycle`, `enableEdgeToEdge` | `2.10.0` / `1.13.0` |
| **JUnit 4 & Compose UI Test** | Testing | JVM unit tests and emulator instrumented UI verification | `4.13.2` / BOM |

---

## 08. System Architecture

### High-Level Component Architecture

```mermaid
flowchart TB
    subgraph UI["Presentation Layer (Jetpack Compose)"]
        App["VaultApp"]
        Home["VaultHomeScreen & ApiKeyCard"]
        Lock["LockScreen"]
        Sheets["AddEditKeySheet / KeyDetailSheet / SettingsAndBackupSheet"]
        Glass["LiquidGlassMeshCanvas + backdrop RenderEffect/AGSL"]
    end

    subgraph State["State & Lifecycle Layer"]
        VM["VaultViewModel"]
        Main["MainActivity (ON_STOP / FLAG_SECURE / BiometricPrompt)"]
        AppCls["ApiVaultApplication (LauncherLightAlias / LauncherDarkAlias)"]
    end

    subgraph DomainData["Data, Crypto & Network Layer"]
        Repo["EncryptedFileVaultRepository (Mutex + Atomic Write)"]
        Crypto["AndroidKeystoreVaultCipher / PassphraseCrypto / PinHasher"]
        Updater["AppUpdateChecker & AppUpdateNotifier"]
        Icons["PlatformIconResolver & PlatformIconCache"]
    end

    subgraph Storage["On-Device Storage"]
        VaultFile[("filesDir/vault.enc")]
        Keystore[("AndroidKeyStore")]
        IconDir[("cacheDir/platform_icons/")]
    end

    Main --> App
    App --> Home & Lock & Sheets
    Home & Lock & Sheets --> Glass
    App <-->|"StateFlow<VaultUiState> / SharedFlow<VaultEvent>"| VM
    Main -->|"onAppBackgrounded()"| VM
    VM --> Repo
    VM --> Updater
    Repo --> Crypto
    Crypto <--> Keystore
    Repo <--> VaultFile
    Home & Sheets --> Icons
    Icons <--> IconDir
```

### Encryption & Backup Data Flow

```mermaid
flowchart LR
    subgraph LocalVault["Local Vault Persistence"]
        Payload["VaultPayload (entries + settings)"] -->|"kotlinx.serialization JSON"| PlainBytes["UTF-8 Bytes"]
        PlainBytes -->|"AES/GCM/NoPadding (AndroidKeyStore)"| Blob["[ivLen | 12B IV | Ciphertext+Tag]"]
        Blob -->|"Write vault.enc.tmp -> rename"| Disk[("filesDir/vault.enc")]
    end

    subgraph PortableBackup["Portable Encrypted Backup (apikeyvault-v1)"]
        ExportEntries["VaultPayload (entries only)"] -->|"JSON UTF-8"| BackupPlain["Plaintext Bytes"]
        Pass["User Passphrase (CharArray)"] -->|"PBKDF2WithHmacSHA256 (120k iter + 16B salt)"| DerivedKey["256-bit AES Key"]
        BackupPlain & DerivedKey -->|"AES/GCM/NoPadding (12B IV, 128b tag)"| Envelope["EncryptedExportEnvelope JSON"]
        Envelope -->|"SAF / Google Drive Share"| BackupFile["api-vault-backup-*.json"]
    end
```

### Lock & Session Lifecycle State Machine

```mermaid
stateDiagram-v2
    [*] --> Loading: App Launch
    Loading --> Unlocked: Vault loaded & PIN not configured
    Loading --> Locked: Vault loaded & PIN configured

    Locked --> BiometricPrompt: biometricEnabled && biometricAvailable
    BiometricPrompt --> Unlocked: onAuthenticationSucceeded
    BiometricPrompt --> Locked: Cancelled / Failed
    Locked --> Unlocked: verifyMasterPin == true

    Unlocked --> Unlocked: Search / Filter / Reveal / Copy / Add / Edit / Delete
    Unlocked --> Locked: MainActivity ON_STOP && lockOnBackground && PIN configured
```

For deeper architectural internals, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## 09. Cryptography and Data Protection

API Vault implements defense-in-depth data protection using standard JDK/Android cryptographic APIs in [`VaultCrypto.kt`](app/src/main/kotlin/com/apikeyvault/app/crypto/VaultCrypto.kt):

- **At-Rest Vault Encryption (`AndroidKeystoreVaultCipher`)**:
  - Generates a 256-bit `AES` key (`api_key_vault_master_key`) inside `AndroidKeyStore` with `BLOCK_MODE_GCM`, `ENCRYPTION_PADDING_NONE`, and `setRandomizedEncryptionRequired(true)`.
  - Each write generates a fresh IV and stores `[ivLength | iv | ciphertext+tag]`.
- **Portable Backup Encryption (`PassphraseCrypto`)**:
  - Derives a 256-bit AES key from the user's passphrase (`CharArray`) using `PBKDF2WithHmacSHA256` with **120,000 iterations** and a **16-byte `SecureRandom` salt**.
  - Encrypts the JSON payload with `AES/GCM/NoPadding` (**12-byte `SecureRandom` IV**, **128-bit GCM authentication tag**) into an `EncryptedExportEnvelope` (`format = "apikeyvault-v1"`).
  - Clears `PBEKeySpec` and wipes passphrase `CharArray` buffers in `finally` blocks after use.
- **Master PIN Verification (`PinHasher`)**:
  - Hashes PINs using `PBKDF2WithHmacSHA256` with **60,000 iterations** and a **16-byte `SecureRandom` salt**, verified via constant-time `MessageDigest.isEqual`.
- **Clipboard & Screen Privacy**:
  - Marks copied secrets with `ClipDescription.EXTRA_IS_SENSITIVE = true` on Android 13+ (`TIRAMISU`).
  - Automatically clears or overwrites the clipboard after the configured interval (`15s`, `30s`, or `60s`).
  - Applies `WindowManager.LayoutParams.FLAG_SECURE` when **Block screenshots** is enabled.

---

## 10. Security Model

| Property | Details |
| :--- | :--- |
| **Implemented Controls** | AES-256-GCM local vault (`vault.enc`), PBKDF2-HMAC-SHA256 backups & PINs, `BiometricPrompt`, `ON_STOP` auto-lock, `FLAG_SECURE`, `EXTRA_IS_SENSITIVE`, clipboard auto-clear, `android:allowBackup="false"`. |
| **Tested Invariants** | Unit tests verify PIN hash verification, backup round-trip encryption & wrong-passphrase rejection, masking lengths, unique token generation, and encrypted repository reload persistence. |
| **Network Exposure** | Strictly limited to cached service favicons (`www.google.com/s2/favicons`), developer avatar (`github.com/vjxkulhari.png`), and GitHub Releases metadata (`api.github.com/repos/vjxkulhari/api-vault/releases/latest`). Raw API keys never leave the device over the network. |
| **Known Limitations** | No third-party security audit; Keystore key is not bound to `setUserAuthenticationRequired(true)`; no PIN retry exponential backoff; debug-signed APK in current GitHub releases; rooted devices or malicious accessibility services can bypass app-level protections while unlocked. |

Read the complete threat model and assumptions in [docs/SECURITY.md](docs/SECURITY.md).

---

## 11. Non-Goals

API Vault is intentionally scoped and is **not** designed to be:

- **A multi-device cloud-synced password manager**: There is no backend server, user account system, or automatic cloud sync; backups are explicit and user-controlled.
- **An online API key validator or proxy**: Stored credentials are not transmitted to third-party APIs to test validity.
- **A general-purpose file or photo vault**: Storage is structured specifically for API keys, labels, environments, base URLs, and notes.
- **Protection against a compromised OS**: Hardware/root-level device compromise is outside the threat model of a user-space Android app.

---

## 12. Project Structure

```text
api-key-vault/
├── app/
│   ├── build.gradle.kts                          # Android app config (minSdk 26, compile/targetSdk 36, v1.0.2)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml               # Permissions, FileProvider, MainActivity & day/night launcher aliases
│       │   ├── kotlin/com/apikeyvault/app/
│       │   │   ├── ApiVaultApplication.kt        # Syncs LauncherLightAlias/DarkAlias with system Night Mode
│       │   │   ├── MainActivity.kt               # Edge-to-edge host, ON_STOP lock, FLAG_SECURE, BiometricPrompt
│       │   │   ├── crypto/VaultCrypto.kt         # AndroidKeystore AES-GCM, PassphraseCrypto, PinHasher, maskApiKey
│       │   │   ├── data/VaultRepository.kt       # Mutex-guarded, atomic encrypted JSON vault & backup repository
│       │   │   ├── model/VaultModels.kt          # ApiKeyEntry, KeyEnvironment, ThemeMode, VaultSettings, Envelopes
│       │   │   ├── network/
│       │   │   │   ├── AppUpdateChecker.kt       # GitHub latest release fetcher & semantic version comparator
│       │   │   │   ├── AppUpdateNotifier.kt      # Android notification channel & update notification builder
│       │   │   │   └── HttpProbe.kt              # HttpURLConnection GET transport abstraction
│       │   │   └── ui/
│       │   │       ├── theme/                    # Color palettes, SF Pro typography, LiquidGlass, backdrop shaders
│       │   │       └── vault/                    # VaultApp, VaultViewModel, VaultScreen, VaultSheets, LockScreen, etc.
│       │   └── res/                              # Day/night adaptive icons, mipmaps, SF Pro fonts, XML configs
│       ├── test/kotlin/com/apikeyvault/app/
│       │   └── VaultCryptoAndRepositoryTest.kt   # 8 JVM unit tests
│       └── androidTest/kotlin/com/apikeyvault/app/ui/vault/
│           └── VaultScreenTest.kt                # 3 Jetpack Compose instrumented UI tests
├── docs/
│   ├── ARCHITECTURE.md                           # Architecture, UDF, persistence & shader pipeline notes
│   ├── CHANGELOG.md                              # Verified release history (v1.0.0 – v1.0.2)
│   ├── SECURITY.md                               # Crypto specs, threat model, limitations & reporting
│   └── assets/                                   # Emulator screenshots (dummy data)
├── gradle/
│   ├── libs.versions.toml                        # Version catalog
│   └── wrapper/                                  # Gradle 9.1.0 wrapper
├── build.gradle.kts                              # Root Gradle plugin declarations
├── settings.gradle.kts                           # Project settings (`APIKeyVault`)
└── README.md
```

---

## 13. Getting Started

### Prerequisites

- **JDK 17** (project sets `jvmToolchain(17)`)
- **Android SDK** with **Compile SDK 36** (`android-36`) installed
- **Android Emulator or Physical Device** running Android 8.0+ (`minSdk = 26`)

### Clone & Build

```bash
git clone https://github.com/vjxkulhari/api-vault.git
cd api-vault
```

Configure `ANDROID_HOME` (or `local.properties` with `sdk.dir=...`), then build and run unit tests:

```bash
# Linux / macOS
./gradlew testDebugUnitTest assembleDebug --no-daemon

# Windows PowerShell
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```

### Install & Launch on Connected Device / Emulator

```bash
./gradlew installDebug --no-daemon
adb shell monkey -p com.apikeyvault.app -c android.intent.category.LAUNCHER 1
```

The debug APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 14. Download and Installation

- **Latest Release**: [API Vault v1.0.2 on GitHub Releases](https://github.com/vjxkulhari/api-vault/releases/tag/v1.0.2)
- **All Releases**: [github.com/vjxkulhari/api-vault/releases](https://github.com/vjxkulhari/api-vault/releases)
- **Supported OS**: Android **8.0 Oreo (API 26)** through Android **16+ (API 36)** (`RenderEffect` blur active on Android 12+; AGSL lens refraction active on Android 13+).

### Sideloading the APK

1. Download `app-debug.apk` from [Releases](https://github.com/vjxkulhari/api-vault/releases/latest).
2. Open the APK on your Android device and allow **Install unknown apps** if prompted.
3. Launch **API Vault** and optionally set a **Master PIN** + **Biometric Unlock** in **Settings & Backup**.

---

## 15. Engineering Philosophy

- **Clear Separation of Concerns**: Cryptographic primitives (`crypto/`), atomic file I/O (`data/`), UI state coordination (`VaultViewModel`), and rendering (`ui/`) are cleanly decoupled behind interfaces (`VaultCipher`, `VaultRepository`, `HttpProbeTransport`) so core logic is testable on the JVM without an Android device.
- **Deterministic State**: `VaultViewModel` merges persistent state and ephemeral UI filters via a single `combine(...)` stream, preventing split-brain state across screens and bottom drawers.
- **Graceful Hardware Degradation**: Visual glass effects scale down cleanly from Android 13+ AGSL shaders -> Android 12 `RenderEffect` blur -> Android 8–11 translucent gradients without sacrificing usability.

---

## 16. Testing and Verification

| Test Suite | Location | Scope | Command |
| :--- | :--- | :--- | :--- |
| **JVM Unit Tests** | `app/src/test/.../VaultCryptoAndRepositoryTest.kt` | Key masking, secure token format, PIN hashing/verification, PBKDF2+GCM backup round-trip & wrong-password rejection, encrypted repo persistence, theme persistence, platform domain resolution, GitHub release update parsing | `./gradlew testDebugUnitTest --no-daemon` |
| **Instrumented UI Tests** | `app/src/androidTest/.../VaultScreenTest.kt` | Masked key rendering, Reveal/Copy presence & absence of Check/Edit/Delete on home cards, update banner visibility, Settings drawer subtitle removal | `./gradlew connectedDebugAndroidTest --no-daemon` |

- **Latest Observed Results (before documentation-only commits)**:
  - `testDebugUnitTest`: **8 / 8 passed** (`0` skipped, `0` failed) using `XorTestCipher` for JVM repository tests (`AndroidKeyStore` itself requires an Android environment).
  - `connectedDebugAndroidTest` (`medium_phone(AVD) - 16`): **3 / 3 passed** (`0` skipped, `0` failed).
- **CI/CD**: No automated `.github/workflows/` CI pipeline is currently configured in this repository.

---

## 17. Documentation

| Document | Description |
| :--- | :--- |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | System layers, atomic persistence, lifecycle auto-lock, and Liquid Glass pipeline |
| [docs/SECURITY.md](docs/SECURITY.md) | Cryptographic algorithms, threat model, security limitations, and disclosure policy |
| [docs/CHANGELOG.md](docs/CHANGELOG.md) | Versioned release history (`v1.0.0`, `v1.0.1`, `v1.0.2`) |

---

## 18. Roadmap

### Completed (`v1.0.0` – `v1.0.2`)

- [x] Offline AES-256-GCM encrypted vault (`AndroidKeyStore`) with atomic file persistence
- [x] Master PIN lock, Biometric unlock, background auto-lock, screenshot blocking, and clipboard auto-clear
- [x] Password-protected backup & restore (`apikeyvault-v1`) with Google Drive share integration
- [x] Apple Liquid Glass dark/light UI, SF Pro Display typography, blurred Settings drawer, and system Night Mode launcher icon aliases
- [x] GitHub Releases update checker and Android notification support

### Proposed Next Steps

- [ ] Release signing configuration & R8/ProGuard verification for `assembleRelease`
- [ ] GitHub Actions workflow for automated unit tests and Android lint checks
- [ ] PIN attempt backoff / lockout policy

---

## 19. Contributing

Contributions, bug reports, and UI/security improvements are welcome:

1. Fork the repository and create a descriptive branch from `main` (e.g., `fix/clipboard-timeout` or `docs/update-architecture`).
2. Follow standard Kotlin coding conventions and preserve existing comments/tests.
3. Run `./gradlew testDebugUnitTest assembleDebug --no-daemon` before opening a pull request.
4. Open an issue or pull request at [github.com/vjxkulhari/api-vault/issues](https://github.com/vjxkulhari/api-vault/issues).

---

## 20. Security Vulnerability Reporting

Please **do not** report security vulnerabilities through public GitHub Issues. Use GitHub's private vulnerability reporting channel at [github.com/vjxkulhari/api-vault/security/advisories/new](https://github.com/vjxkulhari/api-vault/security/advisories/new) or see [docs/SECURITY.md](docs/SECURITY.md) for disclosure instructions.

---

## 21. License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

## 22. Developer and Credits

Developed and maintained by **VJXKULHARI**:

- **GitHub**: [github.com/vjxkulhari](https://github.com/vjxkulhari)
- **Portfolio**: [vjxkulhari.netlify.app](https://vjxkulhari.netlify.app/)
- **LinkedIn**: [linkedin.com/in/vjxkulhari](https://www.linkedin.com/in/vjxkulhari/)
- **Instagram**: [instagram.com/vjxkulhari](https://www.instagram.com/vjxkulhari)

### Acknowledgments

- **Jetpack Compose & AndroidX** teams for Material 3, Lifecycle, and Biometric libraries.
- **Kotlin & Kotlinx Serialization** teams.
- **Kyant0-inspired** `RenderEffect` and AGSL rounded-rectangle backdrop shader architecture adapted for API Vault's Liquid Glass surfaces.
