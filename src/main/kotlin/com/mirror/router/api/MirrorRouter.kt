// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.router.api

/**
 * Open-source interface contract (Apache 2.0) consumed by Kawagebo core.
 * Closed-source implementation resides in Mirror-Router (.aar + .mrpack).
 */
interface MirrorRouter {
    fun init(config: RouterInitConfig): InitReceipt
    fun route(request: RouteRequest): ActionPacket
    fun restore(redactedText: String, vaultHandle: String, consumeVault: Boolean = false): RestoreResult
    fun updateUserOverlay(overlay: UserOverlaySnapshot): Boolean
    fun healthCheck(): RouterHealth
    fun release()

    fun redactForExternal(text: String, traceId: String? = null): OutboundPrivacy =
        OutboundPrivacy(redacted = false, redactedText = null, vaultHandle = null, leakGuardPassed = false)

    fun resolveCardMeta(cardId: String, utterance: String = ""): ResolvedCardMeta? = null

    fun searchCandidateCards(query: String, topK: Int = 8): List<CardCandidateSummary> = emptyList()
}
