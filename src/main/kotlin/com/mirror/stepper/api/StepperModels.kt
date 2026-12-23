// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.stepper.api

/**
 * On-device GUI step-picking request for Mirror-Stepper.
 * Accepts structured raw UI observation inputs (`rawNodesJson`, `ocrLinesJson`, `screenBoundsJson`)
 * and `#FILL_*#` placeholder keys (never raw sensitive PII literals).
 */
data class StepperRequest(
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

enum class StepperAction {
    CLICK,
    FILL,
    SCROLL,
    BACK,
    DONE
}

enum class StepperConfidenceTier {
    HIGH_DIRECT,
    GREY_CONFIRM,
    LOW_FALLBACK
}

enum class StepperAbstainKind {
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
sealed class StepperDecision {
    data class Picked(
        val action: StepperAction,
        val blockId: Int? = null,
        val targetBounds: List<Int>? = null,
        val fillKey: String? = null,
        val scrollDir: String? = null,
        val confidenceTier: StepperConfidenceTier = StepperConfidenceTier.LOW_FALLBACK,
        val totalMs: Double = 0.0
    ) : StepperDecision()

    data class Abstain(
        val abstainKind: StepperAbstainKind = StepperAbstainKind.LOW_CONFIDENCE,
        val totalMs: Double = 0.0
    ) : StepperDecision()

    data class SafetyHandoff(
        val redlineKind: String = "safety_redline",
        val targetBlockId: Int? = null,
        val targetBounds: List<Int>? = null,
        val totalMs: Double = 0.0
    ) : StepperDecision()
}
