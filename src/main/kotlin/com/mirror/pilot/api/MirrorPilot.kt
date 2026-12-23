// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.pilot.api

import com.mirror.stepper.api.MirrorStepper

/**
 * Deprecated compatibility bridge retained for external developers migrating to [MirrorStepper] (`com.mirror.stepper.api`).
 */
@Deprecated(
    message = "Renamed to MirrorStepper (com.mirror.stepper.api.MirrorStepper)",
    replaceWith = ReplaceWith("MirrorStepper", "com.mirror.stepper.api.MirrorStepper")
)
interface MirrorPilot {
    @Suppress("DEPRECATION")
    fun pickStep(request: PilotRequest): PilotDecision
    fun isPilotReady(): Boolean
}

/**
 * Wraps a canonical [MirrorStepper] instance under the deprecated [MirrorPilot] interface.
 */
@Suppress("DEPRECATION")
@Deprecated(
    message = "Use MirrorStepper directly",
    replaceWith = ReplaceWith("this")
)
fun MirrorStepper.asDeprecatedPilot(): MirrorPilot = object : MirrorPilot {
    override fun pickStep(request: PilotRequest): PilotDecision =
        this@asDeprecatedPilot.pickStep(request.toStepperRequest()).toDeprecatedPilotDecision()

    override fun isPilotReady(): Boolean =
        this@asDeprecatedPilot.isStepperReady()
}
