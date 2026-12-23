# Safety Tiers & Fail-Closed Action Boundaries (`T0 / T1 / T2 / RULE_CARD`)

This specification defines the public safety-tier contract enforced across `router-api` (`ActionPacket v1.1`) and `MirrorStepper` (`StepperDecision v1`, canonical for **Mirror-Stepper**).

## 1. Routing Safety Tiers (`safety_tier`)

| Tier Wire Value | Meaning | Host Execution Rule |
| :--- | :--- | :--- |
| `T0_INSTANT` | Low-risk read/navigation/system setting toggle (e.g., brightness, dark mode, opening a benign local utility). | Executes immediately against the user's local `UserOverlaySnapshot` authorization list. |
| `T1_SOFT_NOTICE` | Moderate-impact local action where a brief visual notice or reversible undo cue is appropriate. | Executes with visible on-screen notice (`require_user_confirm` remains `false` unless escalated). |
| `T2_CONFIRM_REQUIRED` | High-risk, irreversible, outbound communication, or unknown-card action (fail-safe default). | **Must stop and request explicit user confirmation** (`require_user_confirm = true`) with a clear `confirm_reason`. |
| `RULE_CARD` | Deterministic policy/rule route handled by host safety gates rather than open-ended app automation. | Routed strictly through deterministic host policy checks; never delegated to unguarded UI clicks. |

> Note: Unknown cards and utterances matching destructive or outbound-commit verbs escalate deterministically to `T2_CONFIRM_REQUIRED` in the open host shell regardless of engine confidence.

## 2. `Mirror-Stepper` Three-State Contract (`StepperDecision`)

1. **`Picked`**: Single on-device UI step (`CLICK`, `FILL`, `SCROLL`, `BACK`, `DONE`) referencing a UI block index (`blockId`) and, for `FILL`, strictly a host-issued `#FILL_*#` placeholder key (raw user PII strings are never permitted on the contract).
2. **`Abstain`**: Fail-closed handoff (`VISION_NEEDED`, `REASONING_NEEDED`, `ASK_USER`, `LOW_CONFIDENCE`, `RATE_LIMITED`, `OTHER`). Never executes a blind fallback tap.
3. **`SafetyHandoff` (`SAFETY_HANDOFF`)**: Unconditional hard stop for redline boundaries.

## 3. Mandatory Human-in-the-Loop Redlines

- **User-Pressed Final Step**: Payments, bank transfers, deletions, system-detected password inputs / OTP verification gates, and privacy-policy consent dialogs always pause and hand control back to the user to press personally.
- **Single-Confirmation Outbound Send (`send_commit`)**: Before sending SMS, chat replies, emails, or public posts, the host presents a confirmation card restating the recipient and draft body, and dispatches only after one explicit confirmation from the user.
- **Fail-Closed Placeholder Guard**: Any credential or sensitive text waiting to be typed stays isolated in the host's local placeholder store and enters `StepperRequest` / `StepperDecision` solely as an opaque `#FILL_*#` token.
