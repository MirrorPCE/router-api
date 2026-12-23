// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.pilot.api

import com.mirror.stepper.api.FallbackStepper

/**
 * Deprecated Apache 2.0 fallback delegating to [FallbackStepper].
 */
@Suppress("DEPRECATION")
@Deprecated(
    message = "Renamed to FallbackStepper (com.mirror.stepper.api.FallbackStepper)",
    replaceWith = ReplaceWith("FallbackStepper", "com.mirror.stepper.api.FallbackStepper")
)
class FallbackPilot(
    private val delegate: FallbackStepper = FallbackStepper()
) : MirrorPilot {
    override fun pickStep(request: PilotRequest): PilotDecision =
        delegate.pickStep(request.toStepperRequest()).toDeprecatedPilotDecision()

    override fun isPilotReady(): Boolean = delegate.isStepperReady()
}
