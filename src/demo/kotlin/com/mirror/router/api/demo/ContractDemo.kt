// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.router.api.demo

import com.mirror.pilot.api.BlockBudgetProfile
import com.mirror.pilot.api.FallbackPilot
import com.mirror.pilot.api.PilotAction
import com.mirror.pilot.api.PilotConfidenceTier
import com.mirror.pilot.api.PilotDecision
import com.mirror.pilot.api.PilotRequest
import com.mirror.router.api.FallbackRouter
import com.mirror.router.api.RouteRequest
import com.mirror.router.api.RouterInitConfig

/**
 * Standalone Apache 2.0 contract walkthrough (`gradle runDemo`).
 * Demonstrates:
 * 1) Fail-closed outbound regex PII redaction and local vault restoration via [FallbackRouter];
 * 2) Three-state GUI step-picking contract (`Picked` / `Abstain` / `SafetyHandoff`) and
 *    `#FILL_*#` placeholder isolation where raw sensitive values never enter the step picker.
 */
fun main() {
    println("=== MirrorPCE router-api (Apache 2.0) Contract Walkthrough ===")

    val router = FallbackRouter()
    val init = router.init(RouterInitConfig(packPath = "open_fallback"))
    println("[1] FallbackRouter initialized: packVersion=${init.packVersion}, noDiskModelFiles=${init.noDiskModelFiles}")

    val userUtterance =
        "帮我查一下寄往 user@example.org、联系电话 139-8765-4321 的快递进度，校验码是 731904"
    val packet = router.route(RouteRequest(text = userUtterance, lang = "zh", traceId = "demo_01"))

    println("[2] Outbound privacy gate (Fallback baseline):")
    println("    routeTarget     = ${packet.routeTarget} (fail-closed without proprietary engine)")
    println("    leakGuardPassed = ${packet.outboundPrivacy.leakGuardPassed}")
    println("    piiTypes        = ${packet.outboundPrivacy.piiTypes}")
    println("    redactedText    = ${packet.outboundPrivacy.redactedText}")

    val vaultHandle = packet.outboundPrivacy.vaultHandle
    if (vaultHandle != null && packet.outboundPrivacy.redactedText != null) {
        val simulatedCloudAnswer = "已为您拟好查询摘要：${packet.outboundPrivacy.redactedText}"
        val restored = router.restore(simulatedCloudAnswer, vaultHandle, consumeVault = true)
        println("[3] Local vault restore (consumed=${restored.ok}):")
        println("    restoredText    = ${restored.restoredText}")
    }

    val fallbackPilot = FallbackPilot()
    val fallbackStep = fallbackPilot.pickStep(
        PilotRequest(
            goal = "Fill recipient phone slot and stop before final payment",
            appPkg = "com.example.checkout",
            blockBudget = BlockBudgetProfile.COMPACT,
            fillKeys = listOf("#FILL_PHONE#"),
            traceId = "demo_step_01"
        )
    )
    println("[4] FallbackPilot open-source decision (zero proprietary weights): $fallbackStep")

    val sampleFillStep: PilotDecision = PilotDecision.Picked(
        action = PilotAction.FILL,
        blockId = 4,
        fillKey = "#FILL_PHONE#",
        confidenceTier = PilotConfidenceTier.HIGH_DIRECT
    )
    val sampleRedlineStop: PilotDecision = PilotDecision.SafetyHandoff(
        redlineKind = "payment_submit",
        targetBlockId = 12
    )
    println("[5] Contract three-state examples:")
    println("    Placeholder fill (zero raw PII in model context) -> $sampleFillStep")
    println("    Independent OR-Gate human redline stop           -> $sampleRedlineStop")
    println("=== Walkthrough complete. Official Mirror Origin bundles the proprietary dual engines. ===")
}
