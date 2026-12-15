// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.pilot.api

/**
 * Pure Apache 2.0 open-source fallback when the proprietary Mirror-Pilot asset is absent.
 * Always fails closed to `Abstain` so L4 open-shell planning / user confirmation takes over.
 */
class FallbackPilot : MirrorPilot {
    override fun pickStep(request: PilotRequest): PilotDecision =
        PilotDecision.Abstain(abstainKind = PilotAbstainKind.LOW_CONFIDENCE)

    override fun isPilotReady(): Boolean = false
}
