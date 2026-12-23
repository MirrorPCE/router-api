// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.router.api.demo

import com.mirror.router.api.FallbackRouter
import com.mirror.router.api.RouteRequest
import com.mirror.router.api.RouterInitConfig
import com.mirror.stepper.api.BlockBudgetProfile
import com.mirror.stepper.api.FallbackStepper
import com.mirror.stepper.api.StepperAction
import com.mirror.stepper.api.StepperConfidenceTier
import com.mirror.stepper.api.StepperDecision
import com.mirror.stepper.api.StepperRequest

/**
 * Standalone Apache 2.0 contract walkthrough (`./gradlew runDemo`).
 * Demonstrates:
 * 1) Fail-closed outbound regex PII redaction and local vault restoration via [FallbackRouter];
 * 2) Mirror-Stepper three-state GUI step-picking contract (`Picked` / `Abstain` / `SafetyHandoff`) and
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

    val fallbackStepper = FallbackStepper()
    val fallbackStep = fallbackStepper.pickStep(
        StepperRequest(
            goal = "Fill recipient phone slot and stop before final payment",
            appPkg = "com.example.checkout",
            blockBudget = BlockBudgetProfile.COMPACT,
            fillKeys = listOf("#FILL_PHONE#"),
            traceId = "demo_step_01"
        )
    )
    println("[4] FallbackStepper open-source decision (zero proprietary weights): $fallbackStep")

    val sampleFillStep: StepperDecision = StepperDecision.Picked(
        action = StepperAction.FILL,
        blockId = 4,
        fillKey = "#FILL_PHONE#",
        confidenceTier = StepperConfidenceTier.HIGH_DIRECT
    )
    val sampleRedlineStop: StepperDecision = StepperDecision.SafetyHandoff(
        redlineKind = "payment_submit",
        targetBlockId = 12
    )
    println("[5] Mirror-Stepper contract three-state examples:")
    println("    Placeholder fill (zero raw PII in model context) -> $sampleFillStep")
    println("    Independent OR-Gate human redline stop           -> $sampleRedlineStop")
    println("=== Walkthrough complete. Official Mirror Origin bundles the proprietary dual engines. ===")
}
