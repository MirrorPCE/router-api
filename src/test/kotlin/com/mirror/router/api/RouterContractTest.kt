// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.router.api

import com.mirror.pilot.api.FallbackPilot
import com.mirror.pilot.api.PilotAbstainKind
import com.mirror.pilot.api.PilotAction
import com.mirror.pilot.api.PilotConfidenceTier
import com.mirror.pilot.api.PilotDecision
import com.mirror.pilot.api.PilotRequest
import com.mirror.pilot.api.asDeprecatedPilot
import com.mirror.stepper.api.BlockBudgetProfile
import com.mirror.stepper.api.FallbackStepper
import com.mirror.stepper.api.MirrorStepper
import com.mirror.stepper.api.StepperAbstainKind
import com.mirror.stepper.api.StepperAction
import com.mirror.stepper.api.StepperConfidenceTier
import com.mirror.stepper.api.StepperDecision
import com.mirror.stepper.api.StepperRequest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RouterContractTest {

    @Test
    fun `FallbackRouter redacts five structured PII classes and restores cleanly from local vault`() {
        val router = FallbackRouter()
        val receipt = router.init(RouterInitConfig(packPath = "open_fallback"))
        assertTrue(receipt.ok)
        assertTrue(receipt.noDiskModelFiles)
        assertFalse(receipt.stepperReady)

        val rawInput =
            "请帮我核对手机号 138-1234-5678、邮箱 alice.dev@example.com、" +
                "身份证 11010119900307123X、卡号 6222 0210 0111 2222 333，验证码是 849201"
        val packet = router.route(RouteRequest(text = rawInput, lang = "zh", traceId = "t_pii_01"))

        assertTrue(packet.ok)
        assertEquals("action_packet_v1.1", packet.schema)
        assertEquals("ASK_USER", packet.routeTarget)
        assertTrue(packet.outboundPrivacy.redacted)
        assertTrue(packet.outboundPrivacy.leakGuardPassed)
        assertEquals(5, packet.outboundPrivacy.piiCount)

        val masked = packet.outboundPrivacy.redactedText
        assertNotNull(masked)
        assertFalse(masked.contains("138-1234-5678"))
        assertFalse(masked.contains("alice.dev@example.com"))
        assertFalse(masked.contains("11010119900307123X"))
        assertFalse(masked.contains("6222 0210 0111 2222 333"))
        assertFalse(masked.contains("849201"))
        assertTrue(
            packet.outboundPrivacy.piiTypes.containsAll(
                listOf("EMAIL", "IDCARD", "BANKCARD", "PHONE", "SECRET")
            )
        )

        val vaultHandle = packet.outboundPrivacy.vaultHandle
        assertNotNull(vaultHandle)

        val externalReply = "已核对：$masked"
        val restored = router.restore(externalReply, vaultHandle, consumeVault = true)
        assertTrue(restored.ok)
        assertTrue(restored.vaultFound)
        assertEquals("已核对：$rawInput", restored.restoredText)

        val secondAttempt = router.restore(externalReply, vaultHandle, consumeVault = false)
        assertFalse(secondAttempt.ok)
        assertFalse(secondAttempt.vaultFound)
    }

    @Test
    fun `MirrorRouter 9-method contract defaults remain fail-closed when unimplemented`() {
        val minimalImpl = object : MirrorRouter {
            override fun init(config: RouterInitConfig) = InitReceipt(ok = true)
            override fun route(request: RouteRequest) = ActionPacket(ok = true, routeTarget = "ASK_USER")
            override fun restore(redactedText: String, vaultHandle: String, consumeVault: Boolean) =
                RestoreResult(ok = false, vaultFound = false, restoredText = redactedText)
            override fun updateUserOverlay(overlay: UserOverlaySnapshot) = true
            override fun healthCheck() = RouterHealth(ok = true, initialized = true)
            override fun release() = Unit
        }

        val defaultPrivacy = minimalImpl.redactForExternal("13900001111")
        assertFalse(defaultPrivacy.leakGuardPassed)
        assertFalse(defaultPrivacy.redacted)
        assertNull(minimalImpl.resolveCardMeta("sample_op"))
        assertTrue(minimalImpl.searchCandidateCards("wifi").isEmpty())
    }

    @Test
    fun `FallbackStepper always fails closed to Abstain and placeholder slot rules hold`() {
        val stepper = FallbackStepper()
        assertFalse(stepper.isStepperReady())

        val req = StepperRequest(
            goal = "Fill contact phone number and stop before payment",
            appPkg = "com.example.shop",
            blockBudget = BlockBudgetProfile.COMPACT,
            fillKeys = listOf("#FILL_PHONE#"),
            traceId = "t_stepper_01"
        )
        val decision = stepper.pickStep(req)
        assertTrue(decision is StepperDecision.Abstain)
        assertEquals(StepperAbstainKind.LOW_CONFIDENCE, decision.abstainKind)

        val placeholderRegex = Regex("^#FILL_[A-Za-z0-9_]+#$")
        val validPick = StepperDecision.Picked(
            action = StepperAction.FILL,
            blockId = 3,
            fillKey = "#FILL_PHONE#",
            confidenceTier = StepperConfidenceTier.HIGH_DIRECT
        )
        assertTrue(placeholderRegex.matches(validPick.fillKey.orEmpty()))
        assertFalse(placeholderRegex.matches("13812345678"))

        val redlineStop = StepperDecision.SafetyHandoff(
            redlineKind = "payment_submit",
            targetBlockId = 9
        )
        assertEquals("payment_submit", redlineStop.redlineKind)
    }

    @Suppress("DEPRECATION")
    @Test
    fun `Deprecated MirrorPilot compatibility bridge delegates losslessly to MirrorStepper`() {
        val fallbackPilot = FallbackPilot()
        assertFalse(fallbackPilot.isPilotReady())
        val fallbackDecision = fallbackPilot.pickStep(
            PilotRequest(
                goal = "Open settings",
                appPkg = "com.example.settings",
                blockBudget = com.mirror.pilot.api.BlockBudgetProfile.TIGHT,
                traceId = "t_compat_01"
            )
        )
        assertTrue(fallbackDecision is PilotDecision.Abstain)
        assertEquals(PilotAbstainKind.LOW_CONFIDENCE, fallbackDecision.abstainKind)

        val fakeStepper = object : MirrorStepper {
            override fun pickStep(request: StepperRequest): StepperDecision =
                StepperDecision.Picked(
                    action = StepperAction.FILL,
                    blockId = 7,
                    fillKey = request.fillKeys.first(),
                    confidenceTier = StepperConfidenceTier.HIGH_DIRECT,
                    totalMs = 15.5
                )

            override fun isStepperReady(): Boolean = true
        }
        val bridgedPilot = fakeStepper.asDeprecatedPilot()
        assertTrue(bridgedPilot.isPilotReady())
        val bridgedPick = bridgedPilot.pickStep(
            PilotRequest(goal = "Fill phone", appPkg = "com.demo", fillKeys = listOf("#FILL_PHONE#"))
        )
        assertTrue(bridgedPick is PilotDecision.Picked)
        assertEquals(PilotAction.FILL, bridgedPick.action)
        assertEquals(7, bridgedPick.blockId)
        assertEquals("#FILL_PHONE#", bridgedPick.fillKey)
        assertEquals(PilotConfidenceTier.HIGH_DIRECT, bridgedPick.confidenceTier)

        val receipt = InitReceipt(ok = true, stepperReady = true)
        assertTrue(receipt.pilotReady)
        val health = RouterHealth(ok = true, initialized = true, stepperReady = true)
        assertTrue(health.pilotReady)
    }

    @Test
    fun `Bundled JSON schemas exist and declare canonical mirrorpce schema IDs`() {
        val expectedSchemas = mapOf(
            "schemas/action_packet_v1.1.schema.json" to "https://mirrorpce.com/schemas/action_packet_v1.1.schema.json",
            "schemas/stepper_decision_v1.schema.json" to "https://mirrorpce.com/schemas/stepper_decision_v1.schema.json",
            "schemas/pilot_decision_v1.schema.json" to "https://mirrorpce.com/schemas/pilot_decision_v1.schema.json",
            "schemas/user_overlay_v1.schema.json" to "https://mirrorpce.com/schemas/user_overlay_v1.schema.json",
        )
        for ((relPath, canonicalId) in expectedSchemas) {
            val file = File(relPath)
            assertTrue(file.isFile, "Expected schema file at $relPath")
            val content = file.readText()
            assertTrue(content.contains("\"\$id\": \"$canonicalId\""), "Missing canonical \$id in $relPath")
        }
    }
}
