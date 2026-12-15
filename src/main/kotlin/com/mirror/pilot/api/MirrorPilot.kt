// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.pilot.api

/**
 * Open-source interface contract (`com.mirror.pilot.api`) for Mirror-Pilot on-device step picking.
 */
interface MirrorPilot {
    fun pickStep(request: PilotRequest): PilotDecision
    fun isPilotReady(): Boolean
}
