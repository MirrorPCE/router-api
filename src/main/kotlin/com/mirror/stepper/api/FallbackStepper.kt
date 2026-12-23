// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.stepper.api

/**
 * Pure Apache 2.0 open-source fallback when the proprietary Mirror-Stepper asset is absent.
 * Always fails closed to `Abstain` so L4 open-shell planning / user confirmation takes over.
 */
class FallbackStepper : MirrorStepper {
    override fun pickStep(request: StepperRequest): StepperDecision =
        StepperDecision.Abstain(abstainKind = StepperAbstainKind.LOW_CONFIDENCE)

    override fun isStepperReady(): Boolean = false
}
