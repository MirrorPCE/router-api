// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 JadeAurum (MirrorPCE)

package com.mirror.router.api

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Open-source reference fallback when proprietary Mirror-Router .aar/.mrpack is absent.
 *
 * Security behavior:
 * - Always runs open-source regex PII redaction before any cloud escalation (`leakGuardPassed = true`
 *   only with non-null `redactedText`), never emitting raw unredacted text to EXTERNAL_BRAIN.
 */
class FallbackRouter(
    private val cardMetaLookup: ((cardId: String, utterance: String) -> ResolvedCardMeta?)? = null,
    private val cardSearchLookup: ((query: String, topK: Int) -> List<CardCandidateSummary>)? = null,
) : MirrorRouter {
    private val localVaults = ConcurrentHashMap<String, Map<String, String>>()

    override fun init(config: RouterInitConfig): InitReceipt =
        InitReceipt(
            ok = true,
            packVersion = "open_fallback_v1",
            noDiskModelFiles = true,
        )

    override fun route(request: RouteRequest): ActionPacket {
        val privacy = redactForExternal(request.text, request.traceId)
        return ActionPacket(
            ok = true,
            traceId = request.traceId ?: "fallback",
            lang = request.lang ?: "zh",
            routeTarget = "ASK_USER",
            routeStage = "OK",
            outboundPrivacy = privacy,
        )
    }

    override fun redactForExternal(text: String, traceId: String?): OutboundPrivacy {
        val (redactedText, map, types) = basicRedact(text)
        val handle = if (map.isNotEmpty()) {
            "fb_${UUID.randomUUID().toString().take(8)}".also { localVaults[it] = map }
        } else null
        return OutboundPrivacy(
            redacted = map.isNotEmpty(),
            redactedText = redactedText,
            vaultHandle = handle,
            leakGuardPassed = true,
            piiCount = map.size,
            piiTypes = types.toList(),
        )
    }

    override fun resolveCardMeta(cardId: String, utterance: String): ResolvedCardMeta? =
        cardMetaLookup?.invoke(cardId, utterance)

    override fun searchCandidateCards(query: String, topK: Int): List<CardCandidateSummary> =
        cardSearchLookup?.invoke(query, topK) ?: emptyList()

    override fun restore(redactedText: String, vaultHandle: String, consumeVault: Boolean): RestoreResult {
        val map = if (consumeVault) localVaults.remove(vaultHandle) else localVaults[vaultHandle]
        if (map == null) return RestoreResult(ok = false, vaultFound = false, restoredText = redactedText)
        var out = redactedText
        for ((tok, raw) in map) out = out.replace(tok, raw)
        return RestoreResult(ok = true, vaultFound = true, restoredText = out)
    }

    override fun updateUserOverlay(overlay: UserOverlaySnapshot): Boolean = true

    override fun healthCheck(): RouterHealth =
        RouterHealth(
            ok = true,
            initialized = true,
            packVersion = "open_fallback_v1",
            noDiskModelFiles = true,
            engineReady = true,
        )

    override fun release() {
        localVaults.clear()
    }

    private fun basicRedact(input: String): Triple<String, Map<String, String>, Set<String>> {
        var out = input
        val map = LinkedHashMap<String, String>()
        val types = LinkedHashSet<String>()
        var phoneIdx = 1
        var emailIdx = 1
        var idIdx = 1
        var cardIdx = 1
        var otpIdx = 1

        val emailRe = Regex("""[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}""")
        out = emailRe.replace(out) { m ->
            val tok = "<EMAIL_${emailIdx++}>"
            map[tok] = m.value
            types += "EMAIL"
            tok
        }
        val idRe = Regex("""(?<!\d)[1-9]\d{5}[\s\-]?\d{8}[\s\-]?\d{3}[\dXx](?!\d)""")
        out = idRe.replace(out) { m ->
            val tok = "<IDCARD_${idIdx++}>"
            map[tok] = m.value
            types += "IDCARD"
            tok
        }
        val cardRe = Regex("""(?<!\d)(?:\d{16,19}|(?:\d{4}[\s\-]){3}\d{4,7})(?!\d)""")
        out = cardRe.replace(out) { m ->
            val tok = "<BANKCARD_${cardIdx++}>"
            map[tok] = m.value
            types += "BANKCARD"
            tok
        }
        val phoneRe = Regex("""(?<!\d)(?:\+?86[\s\-]?)?1[3-9]\d(?:[\s\-]?\d{4}){2}(?!\d)""")
        out = phoneRe.replace(out) { m ->
            val tok = "<PHONE_${phoneIdx++}>"
            map[tok] = m.value
            types += "PHONE"
            tok
        }
        val otpRe = Regex(
            """((?:验证码|校验码|动态码|口令|\botp\b|verification\s*code)\s*(?:[:：是为]|is)?\s*)((?=[0-9A-Za-z]{4,8}(?![0-9A-Za-z]))[0-9A-Za-z]*\d[0-9A-Za-z]*)""",
            RegexOption.IGNORE_CASE,
        )
        out = otpRe.replace(out) { m ->
            val tok = "<OTP_${otpIdx++}>"
            map[tok] = m.groupValues[2]
            types += "SECRET"
            "${m.groupValues[1]}$tok"
        }
        return Triple(out, map, types)
    }
}
