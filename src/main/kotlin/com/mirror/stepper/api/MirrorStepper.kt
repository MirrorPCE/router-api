// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.stepper.api

/**
 * Open-source interface contract (`com.mirror.stepper.api`) for Mirror-Stepper on-device step picking.
 */
interface MirrorStepper {
    fun pickStep(request: StepperRequest): StepperDecision
    fun isStepperReady(): Boolean
}
