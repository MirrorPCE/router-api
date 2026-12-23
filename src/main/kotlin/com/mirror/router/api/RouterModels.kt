// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.router.api

data class RouterInitConfig(
    val packPath: String,
    val licenseFilePath: String? = null,
    val licenseEnvelopeJson: String? = null,
    val userOverlay: UserOverlaySnapshot? = null,
    val tempDir: String? = null
)

data class InitReceipt(
    val ok: Boolean,
    val error: String? = null,
    val packVersion: String? = null,
    val noDiskModelFiles: Boolean = false,
    val hwAesPmull: Boolean = false,
    val stepperReady: Boolean = false,
    val coldTotalMs: Double = 0.0,
    val pssKb: Long = -1
) {
    @Deprecated("Renamed to stepperReady", ReplaceWith("stepperReady"))
    val pilotReady: Boolean
        get() = stepperReady
}

data class RouteRequest(
    val text: String,
    val lang: String? = null,
    val traceId: String? = null
)

enum class OverlayStatus { AVAILABLE, NOT_INSTALLED, UNRELEASED }

data class CardOverlayState(
    val status: OverlayStatus,
    val defaultPkg: String? = null,
    val memberPkgs: List<String> = emptyList()
)

data class ExtraNamedApp(
    val displayName: String,
    val pkg: String,
    val categoryCard: String
)

data class UserOverlaySnapshot(
    val schema: String = "user_overlay_v1",
    val installedPackages: List<String> = emptyList(),
    val cardStates: Map<String, CardOverlayState> = emptyMap(),
    val extraNamedApps: List<ExtraNamedApp> = emptyList()
)

data class ActionTask(
    val segmentText: String,
    val cardId: String,
    val cardName: String,
    val namedApp: String? = null,
    val resolvedPkg: String? = null,
    val overlayStatus: OverlayStatus = OverlayStatus.AVAILABLE,
    val safetyTier: String = "T0_INSTANT",
    val requireUserConfirm: Boolean = false,
    val confirmReason: String? = null,
    val executionDomain: String = "OPERATOR_APP",
    val mirrorFeatureId: String? = null
)

data class AskOption(
    val cardId: String,
    val cardName: String
)

data class OutboundPrivacy(
    val redacted: Boolean = false,
    val redactedText: String? = null,
    val vaultHandle: String? = null,
    val leakGuardPassed: Boolean = false,
    val piiCount: Int = 0,
    val piiTypes: List<String> = emptyList()
)

data class RouteTelemetry(
    val totalMs: Double = 0.0
)

data class ActionPacket(
    val ok: Boolean,
    val schema: String = "action_packet_v1.1",
    val traceId: String = "",
    val lang: String = "zh",
    val routeTarget: String = "ASK_USER",
    val routeStage: String = "",
    val overlayBlocked: Boolean = false,
    val tasks: List<ActionTask> = emptyList(),
    val localCards: List<String> = emptyList(),
    val askOptions: List<AskOption> = emptyList(),
    val outboundPrivacy: OutboundPrivacy = OutboundPrivacy(),
    val telemetry: RouteTelemetry = RouteTelemetry()
)

data class RestoreResult(
    val ok: Boolean,
    val vaultFound: Boolean = false,
    val restoredText: String = ""
)

data class RouterHealth(
    val ok: Boolean,
    val initialized: Boolean = false,
    val packVersion: String? = null,
    val noDiskModelFiles: Boolean = false,
    val engineReady: Boolean = false,
    val stepperReady: Boolean = false,
    val overlayReady: Boolean = false,
    val installedPkgsCount: Int = 0,
    val pssKb: Long = -1
) {
    @Deprecated("Renamed to stepperReady", ReplaceWith("stepperReady"))
    val pilotReady: Boolean
        get() = stepperReady
}

data class ResolvedCardMeta(
    val cardId: String,
    val cardName: String,
    val overlayStatus: OverlayStatus = OverlayStatus.AVAILABLE,
    val resolvedPkg: String? = null,
    val safetyTier: String = "T2_CONFIRM_REQUIRED",
    val requireUserConfirm: Boolean = true,
    val confirmReason: String? = null,
    val executionDomain: String = "OPERATOR_APP",
    val mirrorFeatureId: String? = null
)

data class CardCandidateSummary(
    val cardId: String,
    val cardName: String,
    val executionDomain: String = "OPERATOR_APP"
)
