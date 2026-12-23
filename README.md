# MirrorPCE `router-api`

> **Narrow, open-source interface contract (`Apache License 2.0`)** connecting **Mirror Origin（镜·始）** and compatible Personal Cognitive Exoskeleton (PCE) hosts to interchangeable on-device routing, outbound privacy redaction, and GUI step-picking engines (`Mirror-Router` & `Mirror-Stepper`).  
> Official site: **[mirrorpce.com/en](https://mirrorpce.com/en)** · Developers: **[mirrorpce.com/en/developers](https://mirrorpce.com/en/developers)** · Licensing: **[mirrorpce.com/en/licensing](https://mirrorpce.com/en/licensing)**

> **Note**: To keep module naming clearly distinct from third-party desktop screen-mirroring tools, the on-device UI step-picking engine previewed in earlier notes as `Mirror-Pilot` is now canonically named **`Mirror-Stepper`**. Legacy `com.mirror.pilot.api` types and `pilot_decision_v1.schema.json` remain bundled as `@Deprecated` compatibility bridges so existing clones continue to compile without breaking changes.

### At a Glance (15-Second Summary)

- **What this repo is**: Pure Kotlin (JVM 17) narrow interface contracts (`MirrorRouter`, `MirrorStepper`), Draft 2020-12 JSON Schemas (`action_packet_v1.1`, `stepper_decision_v1`, `user_overlay_v1`, plus deprecated alias `pilot_decision_v1`), and Apache 2.0 fail-closed fallbacks (`FallbackRouter`, `FallbackStepper`) decoupling PCE hosts from interchangeable on-device routing, PII redaction, and GUI step-picking engines.
- **Verify locally in one command** (JDK 17+, Gradle Wrapper 8.13 included, zero proprietary binaries or API keys required):
  ```bash
  ./gradlew test
  ```
- **Current status & honest boundaries (as of 2026-12)**:
  - The **Mirror Origin** Android 12+ host application is still in pre-launch real-device stabilization; **no public APK download is open yet** (release notice waitlist: [mirrorpce.com/en/download](https://mirrorpce.com/en/download)).
  - Dual-device benchmark figures published in our docs come from **internal controlled team tests**; **no independent third-party security audit has been completed yet**.
  - This repository contains **only** the Apache 2.0 interface contracts, schemas, and fallbacks—never closed-source `.aar` / `.mrpack` / `.so` artifacts.
- **English links**: Interactive WebView safety state-machine lab: **[mirrorpce.com/en/labs/webview-safety](https://mirrorpce.com/en/labs/webview-safety)** · Developer docs: **[mirrorpce.com/en/developers](https://mirrorpce.com/en/developers)** · Pre-launch waitlist: **[mirrorpce.com/en/download](https://mirrorpce.com/en/download)**

---

## 1. Three-Layer Licensing & IP Boundary (Strict Separation)

| Layer | Scope | License / Ownership | Public Availability |
| :--- | :--- | :--- | :--- |
| **Layer 1 · Host Application Shell** | **Mirror Origin（镜·始）** Android host skeleton, deterministic safety gates (`RuleGate`), memory isolation, and UI | **`PolyForm Noncommercial 1.0.0`** + `ADDITIONAL-PERMISSION.md` (PCE architecture whitepaper `MirrorPCE/pce-spec`: `CC BY-NC 4.0`; neutral user data export & portability format specs: `CC BY 4.0`) | Source available, free for personal use; commercial use requires written permission (`contact@mirrorpce.com`). |
| **Layer 2 · Narrow Interface Contract (This Repo)** | `MirrorRouter`, `MirrorStepper` (plus `@Deprecated` `MirrorPilot` bridge), data models, JSON Schemas, safety tiers (`T0/T1/T2/RULE_CARD`), and `FallbackRouter` / `FallbackStepper` | **`Apache License 2.0`** (Copyright 2026 JadeAurum (MirrorPCE)) | **Open source** — guarantees zero vendor lock-in and full engine substitutability. |
| **Layer 3 · Dual Engines (Closed-Source Proprietary)** | **Mirror-Router** + **Mirror-Stepper** compiled `.aar` (`libmirror_router.so`) and encrypted `.mrpack` model packs | **Permanently Closed-Source Proprietary** — owned & maintained by **JadeAurum (玉可金)** | Bundled exclusively with official **Mirror Origin** builds via authorization from JadeAurum. **Not distributed as a standalone free binary SDK.** |

> **Important Notice**: This repository contains **zero** closed-source binaries (`.aar`, `.mrpack`, `.so`), model weights, or private rule tables. Removing or replacing the proprietary engines leaves the open host cleanly compilable against `FallbackRouter` and `FallbackStepper`. For commercial or OEM licensing inquiries regarding the dual engines, contact `contact@mirrorpce.com`.

---

## 2. What Is Inside

- **Kotlin JVM 17 Contracts**:
  - [`MirrorRouter.kt`](./src/main/kotlin/com/mirror/router/api/MirrorRouter.kt) & [`RouterModels.kt`](./src/main/kotlin/com/mirror/router/api/RouterModels.kt) — 9-method routing (`6` core + `3` default extension methods), outbound PII redaction, vault restoration, overlay sync, and health contract (`ActionPacket v1.1`).
  - [`FallbackRouter.kt`](./src/main/kotlin/com/mirror/router/api/FallbackRouter.kt) — Apache 2.0 fail-closed regex redaction & fallback reference implementation.
  - [`MirrorStepper.kt`](./src/main/kotlin/com/mirror/stepper/api/MirrorStepper.kt) & [`StepperModels.kt`](./src/main/kotlin/com/mirror/stepper/api/StepperModels.kt) — Three-state on-device GUI step-picking contract (`Picked` / `Abstain` / `SafetyHandoff`) for **Mirror-Stepper** with `#FILL_*#` placeholder-only guard.
  - [`FallbackStepper.kt`](./src/main/kotlin/com/mirror/stepper/api/FallbackStepper.kt) — Apache 2.0 fail-closed fallback (always returns `Abstain` so the host planner or user takes over).
  - [`com.mirror.pilot.api/*`](./src/main/kotlin/com/mirror/pilot/api/) — `@Deprecated` lightweight compatibility delegation bridge (`MirrorPilot`, `PilotModels`, `FallbackPilot`) preserved for backward compatibility.
- **JSON Schemas** (Draft 2020-12, canonical `$id` under `https://mirrorpce.com/schemas/`):
  - [`action_packet_v1.1.schema.json`](./schemas/action_packet_v1.1.schema.json)
  - [`stepper_decision_v1.schema.json`](./schemas/stepper_decision_v1.schema.json) *(canonical **Mirror-Stepper** decision schema)*
  - [`pilot_decision_v1.schema.json`](./schemas/pilot_decision_v1.schema.json) *(deprecated alias preserved for backward compatibility)*
  - [`user_overlay_v1.schema.json`](./schemas/user_overlay_v1.schema.json)
- **Safety & Compliance Docs**:
  - [`docs/SAFETY_TIERS.md`](./docs/SAFETY_TIERS.md) — `T0_INSTANT`, `T1_SOFT_NOTICE`, `T2_CONFIRM_REQUIRED`, `RULE_CARD`, `SafetyHandoff`, and `send_commit` human-in-the-loop rules.
  - [`THIRD_PARTY_NOTICES.md`](./THIRD_PARTY_NOTICES.md) & [`licenses/`](./licenses/) — Upstream open-source license texts (`Apache-2.0`, `MNN`, `MIT` for `llama.cpp`, `Qwen`, and Android NDK `libc++_shared.so` Apache 2.0 with LLVM Exception).

---

## 3. Build, Test & Interactive Walkthrough

This module compiles and runs standalone with JDK 17+ using the bundled Gradle Wrapper 8.13 (Kotlin JVM `2.2.21`), with zero proprietary binaries required:

```bash
# Compile pure Apache 2.0 interface contract JAR
./gradlew assemble

# Run JUnit contract, regex PII redaction/vault restore, schema ID, and backward-compat tests
./gradlew test

# Run standalone interactive CLI walkthrough (PII redaction + Mirror-Stepper three-state safety gates)
./gradlew runDemo
```

---

## 4. 中文简述

> **注**：为使模块命名与第三方桌面投屏工具保持清晰区分，此前预告中暂称 `Mirror-Pilot` 的端侧界面选步引擎，现正式定名为 **`Mirror-Stepper（选步引擎）`**（公开契约包内同步保留 `@Deprecated` 的 `com.mirror.pilot.api` 与 `pilot_decision_v1.schema.json` 兼容别名）。

本仓库仅公开 **MirrorPCE** 的极窄接口契约层（**`Apache License 2.0`**）：包含 `MirrorRouter` / `MirrorStepper` 接口定义、JSON Schemas、安全分级规范（`T0 / T1 / T2 / RULE_CARD`）与 `FallbackRouter` / `FallbackStepper` 占位实现，确保上层宿主应用永不锁死、可自由编译与替换底层引擎。

- **闭源双引擎（`Mirror-Router` 路由引擎 + `Mirror-Stepper` 选步引擎的 `.aar` 与 `.mrpack`）** 由 **JadeAurum（玉可金）** 独立持有并永久闭源，已授权官方 **镜·始（Mirror Origin）** 沿用，**不对外发放免费二进制 SDK**；企业与 OEM 合作请联系 `contact@mirrorpce.com`。
- 更多架构边界、双真机实测与合规说明请参阅官网：[https://mirrorpce.com/router](https://mirrorpce.com/router) 与 [https://mirrorpce.com/trust](https://mirrorpce.com/trust)。
