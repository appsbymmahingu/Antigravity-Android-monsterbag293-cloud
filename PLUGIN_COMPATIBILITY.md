# Antigravity for Android — Plugin Compatibility Guide

Some Antigravity Marketplace plugins cannot run inside the **on-device Android PRoot** environment due to Android kernel/SELinux restrictions or desktop-only dependencies.

> [!NOTE]
> **Why `exebox` / trusted-CLI plugins fail on Android:**  
> Antigravity `2.38.0`–`2.40.0`'s `language_server` enforces its `exebox` Linux user-namespace sandbox (`CLONE_NEWUSER`) whenever a command invokes a trusted plugin CLI—even if `BypassSandbox: true` is passed. Android's kernel and SELinux block non-root apps from creating user namespaces (`CLONE_NEWUSER`), causing `fork/exec /usr/bin/language_server: operation not permitted`.

---

## ❌ Plugins That Do Not Work (On-Device PRoot Mode)

### 1. Trusted-CLI (`exebox`-Forced) Plugins
These plugins invoke local Go/CLI binaries that `language_server` forces through its `exebox` Linux namespace sandbox (`fork/exec /usr/bin/language_server: operation not permitted`):

| Plugin | ID | Reason |
|--------|----|--------|
| **Google Drive** | `gdrive` | Drops `BypassSandbox: true` and forces `exebox` (`CLONE_NEWUSER` blocked by Android). |
| **Gmail** | `gmail` | Uses the same Antigravity-managed OAuth/trusted-CLI `exebox` sandbox model as `gdrive`. |
| **Google Docs / Sheets / Slides** | `gdocs`, `gsheets`, `gslides` | Google Workspace CLI tools gated by the same `exebox` permission model. |
| **Google Cloud Developer (`gcloud`)** | `google-cloud-developer` | `gcloud` CLI invocations gated through `language_server` fail when `exebox` attempts `CLONE_NEWUSER`. |

### 2. Desktop-Only / Local Host Hardware Plugins
These plugins require a desktop OS, local Chrome binary, or host USB/ADB daemon rather than an unprivileged Android PRoot container:

| Plugin | ID | Reason |
|--------|----|--------|
| **Chrome DevTools** | `chrome-devtools-plugin` | Requires a local desktop Google Chrome / Puppeteer runtime. |
| **Android CLI** | `android-cli-plugin` | Requires host Android SDK / `adb` daemon tooling targeting a connected device. |
| **Dart and Flutter (Full Device/Emulator Flow)** | `flutter` | Native Dart MCP / local mobile emulator & desktop build toolchains require host SDKs outside PRoot (pure Dart analysis/skills still work). |

---

## ⚠️ Partially Compatible Plugins (API Key / HTTP Works, CLI / ADC Restricted)

| Plugin | ID | Notes |
|--------|----|-------|
| **Gemini API** | `gemini-api` | Python/Node SDK & REST API workflows work in PRoot; any `exebox`-wrapped CLI calls hit `CLONE_NEWUSER`. |
| **Google Developer Knowledge** | `google-developer-knowledge` | Works when configured with a Developer Knowledge API key / remote MCP; `gcloud` ADC authentication hits `exebox`. |

---

## ✅ What *Does* Work on Android

- **Remote / Managed HTTP & SSE MCP Servers** (no local `exebox` CLI required):
  - **Developer & Cloud:** `cloudflare`, `vercel-plugin`, `supabase`, `context7`, `mongodb-atlas`, `grafana-cloud-mcp`, `sentinelone-purple-mcp`
  - **Design & Productivity:** `figma`, `canva`, `notion`, `linear`
  - **Business & Automation:** `stripe`, `zapier`, `n8n-skills`
- **Skills, Rules & Python/Web SDK Plugins:** `google-antigravity-sdk`, `google_maps_platform`, `scientific-literature`, and any text-only skills or prompt extensions.
- **Standard PRoot Shell & Dev Tools:** `python3`, `pip`, `node`, `npm`, `git`, `curl`, `bash` running normal commands outside `exebox`.
- **Google Drive / Workspace OAuth Sign-In UI:** Signing in and viewing connection status works; only `exebox`-enforced CLI execution is blocked on-device.

---

> **Tracking:** PRoot sandbox & plugin reliability improvements are tracked under **Phase 4** in [PLAN_v1.4.0.md](Plans/PLAN_v1.4.0.md).
