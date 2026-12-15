# Antigravity for Android — v1.4.0 Release Plan

**Target Version:** `1.4.0` (`versionCode = 7`)  
**Theme:** Material 3 Dynamic Device Theme, In-App Auto-Updater, PRoot Plugin Reliability & Performance

---

## Overview

**v1.3.0** delivered Antigravity `2.38.0` support, fast cold-start, edge-to-edge UI, OS-style Aurora onboarding, embedded Git OAuth (with Google Sign-In) + on-demand PRoot Git login prompting, duplicate conversation cleanup, and landscape inset fixes.

**v1.4.0** is a major polish & platform release structured across 6 phases.

---

## Phase 1: Material 3 Dynamic Color ("Default Device Theme") & UI Polish

- [x] Add **"Default Device Theme (Material 3)"** toggle directly inside Antigravity's in-app **Appearance** settings section (synced via JS bridge to `SharedPreferences`), removing the separate Host Settings toggle.
- [x] Auto-detect `isSystemInDarkTheme()` on Android 12+ (`API 31+`) to pick `dynamicLightColorScheme(context)` vs `dynamicDarkColorScheme(context)` (falling back gracefully on older Android).
- [x] Edit **only** root **Background** (`colorScheme.background`), **Foreground** (strictly `#000000` or `#FFFFFF` from background luminance), and **Accent** (`colorScheme.secondary`) without overriding internal UI component colours.
- [x] Apply live theme updates to the WebView and native Compose sheets without requiring an app restart.
- [x] **Pinned Home Screen Shortcut (`AntigravityShortcutHelper`):** Optional, low-pressure pinned launcher shortcut (available from Host Settings via **Add Shortcut**) that matches the launcher's exact adaptive icon shape and size, using the extracted Antigravity logo from `jetski-bundle.zip` once downloaded.
- [x] **Antigravity Modal Dialog Redesign:** Unified `AntigravityModalDialog` in `core/designsystem` with rounded 24dp surfaces, tinted icon header badge, version/channel pill, Material 3 Dynamic Theme awareness, and pill action buttons across Update Available, Permissions, and Git Login prompts.

---

## Phase 2: In-App Nightly & Stable Auto-Updater

- [x] Add GitHub Actions workflow (`.github/workflows/nightly.yml`) to build signed nightly APKs on schedule/manual dispatch and publish `nightly.json` metadata (`commitSha`, `versionCode`, `sha256`, `apkUrl`).
- [x] Add **Release Channel (Stable / Nightly)** toggle and **Check for App Updates** action in Host Settings.
- [x] Implement in-app update check, SHA-256 verification, and one-tap `FileProvider` + `REQUEST_INSTALL_PACKAGES` Package Installer flow with **"Skip this build"** support.

---

## Phase 3: On-Device Performance & Memory Optimization

- [x] Fix Issue #8 OOM crash in `LocalBackendLifecycleManager.startProjectChatSyncLoop` by replacing full-file `readBytes()` with 64 KB chunked streaming + per-chat project caching, and extend `content-visibility: auto` to large `.md` files, diffs, and conversation step lists.
- [x] Reduce WebView/JS memory churn (debounced `MutationObserver` in `JetskiBundleLoader`, `ComponentCallbacks2.onTrimMemory` WebView cache release in `JetskiWebViewHost`) and tune PRoot chat-sync polling (`10s` normal, `25s` under battery-saver / moderate+ thermal pressure).
- [x] Verify smooth scrolling and zero UI jank on mid-range phones and tablets.

---

## Phase 4: Plugin & Context Provider Reliability inside PRoot

- [x] Investigate and harden PRoot sandbox handling: force `enableTerminalSandbox: false` in `JetboxWriteState` & `SendUserCascadeMessage`/`StartCascade`, expose `/tmp/gemini_app/antigravity/bin` in `PATH`, and document Android kernel `CLONE_NEWUSER` (`exebox`) boundaries in [PLUGIN_COMPATIBILITY.md](../PLUGIN_COMPATIBILITY.md).
- [x] Harden plugin auth, attachments, and sidecar directories inside PRoot: migrate any non-symlink `/root/.gemini` files into `/tmp/gemini_app` before symlinking, ensure `config/plugins`, `uploads`, `antigravity/brain`, `antigravity/scratch`, and `antigravity/bin` are writable on boot.

---

## Phase 5: Multi-Device & Multi-Backend Verification

- [x] Verify On-Device Standalone, Antigravity `2.39.0` / `2.40.0` runtime & migration, and native Settings API keys.
- [x] Test **Pixel 10a / Pixel 10 Pro** (Android 16 M3 Light & Dark dynamic themes, portrait & landscape) and **Galaxy Tab A8 (SM-X200)** (`ARMv8.0` QEMU mode).

---

## Phase 6: Release Prep, Version Bump & Release Notes

- [x] Bump `app/build.gradle.kts` to `versionCode = 7` / `versionName = "1.4.0"`.
- [x] Run final full unit test suites (`testDebugUnitTest`) and `assembleRelease`.
- [x] Update `README.md` (`v1.4.0` / `2.40.0`) and prepare `Updates/RELEASE_v1.4.0.md` with final APK size & SHA-256.
- [x] Audit `git status` & `.gitignore` (zero APKs, upstream binaries, or secrets) before pushing `v1.4.0`.
