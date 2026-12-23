// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.pilot.api

import com.mirror.stepper.api.StepperAbstainKind
import com.mirror.stepper.api.StepperAction
import com.mirror.stepper.api.StepperConfidenceTier
import com.mirror.stepper.api.StepperDecision
import com.mirror.stepper.api.StepperRequest

/**
 * Deprecated compatibility alias for [com.mirror.stepper.api.BlockBudgetProfile].
 */
@Deprecated(
    message = "Renamed to com.mirror.stepper.api.BlockBudgetProfile",
    replaceWith = ReplaceWith("BlockBudgetProfile", "com.mirror.stepper.api.BlockBudgetProfile")
)
typealias BlockBudgetProfile = com.mirror.stepper.api.BlockBudgetProfile

@Suppress("DEPRECATION")
@Deprecated(
    message = "Renamed to StepperRequest (com.mirror.stepper.api.StepperRequest)",
    replaceWith = ReplaceWith("StepperRequest", "com.mirror.stepper.api.StepperRequest")
)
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
) {
    fun toStepperRequest(): StepperRequest = StepperRequest(
        goal = goal,
        appPkg = appPkg,
        rawNodesJson = rawNodesJson,
        ocrLinesJson = ocrLinesJson,
        screenBoundsJson = screenBoundsJson,
        activity = activity,
        blockBudget = blockBudget,
        skillHint = skillHint,
        history = history,
        fillKeys = fillKeys,
        fillRoles = fillRoles,
        traceId = traceId
    )
}

@Deprecated(
    message = "Renamed to StepperAction (com.mirror.stepper.api.StepperAction)",
    replaceWith = ReplaceWith("StepperAction", "com.mirror.stepper.api.StepperAction")
)
enum class PilotAction {
    CLICK,
    FILL,
    SCROLL,
    BACK,
    DONE
}

@Deprecated(
    message = "Renamed to StepperConfidenceTier (com.mirror.stepper.api.StepperConfidenceTier)",
    replaceWith = ReplaceWith("StepperConfidenceTier", "com.mirror.stepper.api.StepperConfidenceTier")
)
enum class PilotConfidenceTier {
    HIGH_DIRECT,
    GREY_CONFIRM,
    LOW_FALLBACK
}

@Deprecated(
    message = "Renamed to StepperAbstainKind (com.mirror.stepper.api.StepperAbstainKind)",
    replaceWith = ReplaceWith("StepperAbstainKind", "com.mirror.stepper.api.StepperAbstainKind")
)
enum class PilotAbstainKind {
    VISION_NEEDED,
    REASONING_NEEDED,
    ASK_USER,
    LOW_CONFIDENCE,
    RATE_LIMITED,
    OTHER
}

@Suppress("DEPRECATION")
@Deprecated(
    message = "Renamed to StepperDecision (com.mirror.stepper.api.StepperDecision)",
    replaceWith = ReplaceWith("StepperDecision", "com.mirror.stepper.api.StepperDecision")
)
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

@Suppress("DEPRECATION")
internal fun StepperDecision.toDeprecatedPilotDecision(): PilotDecision = when (this) {
    is StepperDecision.Picked -> PilotDecision.Picked(
        action = PilotAction.valueOf(action.name),
        blockId = blockId,
        targetBounds = targetBounds,
        fillKey = fillKey,
        scrollDir = scrollDir,
        confidenceTier = PilotConfidenceTier.valueOf(confidenceTier.name),
        totalMs = totalMs
    )
    is StepperDecision.Abstain -> PilotDecision.Abstain(
        abstainKind = PilotAbstainKind.valueOf(abstainKind.name),
        totalMs = totalMs
    )
    is StepperDecision.SafetyHandoff -> PilotDecision.SafetyHandoff(
        redlineKind = redlineKind,
        targetBlockId = targetBlockId,
        targetBounds = targetBounds,
        totalMs = totalMs
    )
}
