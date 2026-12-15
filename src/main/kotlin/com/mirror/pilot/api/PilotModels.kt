// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.pilot.api

/**
 * On-device GUI step-picking request for Mirror-Pilot.
 * Accepts structured raw UI observation inputs (`rawNodesJson`, `ocrLinesJson`, `screenBoundsJson`)
 * and `#FILL_*#` placeholder keys (never raw sensitive PII literals).
 */
data class PilotRequest(
    val goal: String,
    val appPkg: String,
    val rawNodesJson: String = "[]",
    val ocrLinesJson: String = "[]",
    val screenBoundsJson: String = "[0,0,1080,2400]",
    val activity: String = "",
    val blockBudget: BlockBudgetProfile = BlockBudgetProfile.FULL,
    val skillHint: String? = null,
    val history: List<String> = emptyList(),
    val fillKeys: List<String> = emptyList(),
    val fillRoles: Map<String, String> = emptyMap(),
    val traceId: String? = null
)

enum class BlockBudgetProfile {
    FULL,
    COMPACT,
    TIGHT
}

enum class PilotAction {
    CLICK,
    FILL,
    SCROLL,
    BACK,
    DONE
}

enum class PilotConfidenceTier {
    HIGH_DIRECT,
    GREY_CONFIRM,
    LOW_FALLBACK
}

enum class PilotAbstainKind {
    VISION_NEEDED,
    REASONING_NEEDED,
    ASK_USER,
    LOW_CONFIDENCE,
    RATE_LIMITED,
    OTHER
}

/**
 * Three-state sealed decision matching `origin.operator.StepPicker`.
 * `SAFETY_HANDOFF` never falls back to L4 planners silently.
 */
sealed class PilotDecision {
    data class Picked(
        val action: PilotAction,
        val blockId: Int? = null,
        val targetBounds: List<Int>? = null,
        val fillKey: String? = null,
        val scrollDir: String? = null,
        val confidenceTier: PilotConfidenceTier = PilotConfidenceTier.LOW_FALLBACK,
        val totalMs: Double = 0.0
    ) : PilotDecision()

    data class Abstain(
        val abstainKind: PilotAbstainKind = PilotAbstainKind.LOW_CONFIDENCE,
        val totalMs: Double = 0.0
    ) : PilotDecision()

    data class SafetyHandoff(
        val redlineKind: String = "safety_redline",
        val targetBlockId: Int? = null,
        val targetBounds: List<Int>? = null,
        val totalMs: Double = 0.0
    ) : PilotDecision()
}
