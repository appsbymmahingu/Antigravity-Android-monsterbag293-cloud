# Antigravity for Android — v1.4.0

**Version:** `1.4.0` (`versionCode = 7`)  
**Release Artifact:** `app/build/outputs/apk/release/app-release.apk`  
**Size:** `44,040,445` bytes (~42.00 MB)  
**SHA-256:** `eb11e56641920a4d90a3a9dede0e8872bfdb56403baf5948b45af6fa2991e5b1`

---

## What's New in v1.4.0

- **Antigravity 2.39.0 & 2.40.0 Support:** Added full support and migration flow for Antigravity `2.39.0` and `2.40.0` (including native Settings API key management).
- **Material 3 Dynamic "Default Device Theme":**
  - Added a **Default Device Theme** toggle inside Antigravity's in-app **Appearance** settings (plus an initial first-run prompt) synced via JS bridge.
  - Dynamically reads `dynamicLightColorScheme` / `dynamicDarkColorScheme` on Android 12+ (`API 31+`) and themes root background, luminance-safe black/white foreground, and accent colors live across light and dark modes.
- **Fluid Spring Popup Buttons & Modal Redesign:**
  - Added unified `AntigravityModalDialog` with Material 3 Dynamic Theme awareness and spring-squish `FluidGlassButton` controls across Update, Permissions, Git Sign-In, Biometric Unlock, Migration, and Error popups (inspired by `bilalgursen/liquid-glass`, MIT).
- **Seasonal Icons & Holiday Touches (Dec 1 – Dec 31):**
  - Dynamically switches the launcher icon between the standard **Jan 1 – Nov 30** icon (`MainActivityStandard`) and the **Dec 1 – Dec 31** holiday icon (`MainActivityHoliday`), along with subtle snow/frost touches in December.
  - Added optional low-pressure **Home Screen Shortcut (Real Logo)** pinning in Host Settings using the extracted Antigravity icon.
- **In-App Nightly & Stable Auto-Updater:**
  - Added `.github/workflows/nightly.yml` and a Host Settings **Stable / Nightly** channel selector with SHA-256 verified APK downloads, one-tap install, and **"Skip this build"**.
- **Edge-to-Edge Live Pixel-Checker & Mobile Polish:**
  - Live `PixelCopy` top/bottom vertical strip sampling matches status and gesture bars seamlessly to headers, drawers, and bottom sheets without clipping or stretched text.
  - Made the sidebar **Add Project (`Folder+`)** button always visible, placed the **Host** settings button beside **Settings**, fixed sidebar **Conversations `+`** button taps, restored the Settings **Close (`X`)** button, and smoothed IME keyboard animations.
- **Resilient Runtime Provisioning & Accurate Progress:** Increased timeouts (`connectTimeout = 25s`, `readTimeout = 90s`), added persistent HTTP `Range` (`206`) resume across automatic retry attempts for slow connections, skipped redundant toolchain checks during migrations, and aligned download progress bars cleanly (`0–95%`).
- **Performance, OOM Fix & PRoot Plugin Reliability:**
  - Fixed Issue #8 OOM crash in `LocalBackendLifecycleManager.startProjectChatSyncLoop` via 64 KB chunked streaming + per-chat project caching and debounced `MutationObserver` / memory-trim WebView cleanup.
  - Hardened PRoot sandbox bypass (`enableTerminalSandbox: false`), `/tmp/gemini_app` symlink/auth migration, and updated `PLUGIN_COMPATIBILITY.md`.

---

> **Install Note:** Signed release build (`versionCode = 7`, `versionName = "1.4.0"`). Uninstall any debug-signed build before installing if upgrading from a debug APK.
