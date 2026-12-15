package dev.ssha.hotm

import java.math.BigDecimal

internal class PickaxeResetTracker {
    private var cooling = false
    private var cooldownObserved = false
    private var ability: String? = null
    private var usedAt: Long? = null
    var readyAt: Long? = null
        private set
    var observedCooldownMillis: Long? = null
        private set
    private var lastNotifyAt: Long? = null

    fun observe(rows: List<String>, now: Long): Boolean {
        val row = rows.map { it.replace(Regex("§."), "").trim() }.firstOrNull {
            it.substringBefore(':') in abilities
        } ?: return false
        val name = row.substringBefore(':')
        if (ability != null && ability != name) reset()
        ability = name
        val value = row.substringAfter(':').trim()
        if (value.equals("Available", true) || value.equals("Ready", true)) {
            // A stale Available row can linger for a tick after the use message.
            if (cooling && !cooldownObserved) return false
            return ready(now)
        }
        val remaining = durationMillis(value) ?: return false
        if (remaining == 0L) {
            if (cooling && !cooldownObserved) return false
            return ready(now)
        }
        cooling = true
        cooldownObserved = true
        readyAt = now + remaining
        usedAt?.let { observedCooldownMillis = now - it + remaining }
        return false
    }

    fun message(message: String, now: Long): Boolean {
        val text = message.replace(Regex("§."), "").trim()
        Regex("^You used your (.+?) Pickaxe Ability!$").matchEntire(text)?.let {
            if (it.groupValues[1] in abilities) {
                ability = it.groupValues[1]
                usedAt = now
                cooling = true
                cooldownObserved = false
                readyAt = null
            }
        }
        // Hypixel sends readiness as "Mining Speed Boost is now available!" (no "Your" or "Pickaxe Ability" wrapper).
        if (Regex("(?i)^(?:Your )?(?:(?:Mining Speed Boost|Pickobulus|Gemstone Infusion|Maniac Miner|Vein Seeker)(?: Pickaxe Ability)?|Pickaxe Ability) (?:is (?:now )?(?:available|ready)|(?:has been |was )reset)[!.]$").matches(text)) {
            return notifyReady(now)
        }
        return false
    }

    // Chat readiness always notifies, even when the use message was missed; repeats within 5 s are suppressed.
    private fun notifyReady(now: Long): Boolean {
        val fresh = lastNotifyAt?.let { now - it > 5_000L } ?: true
        ready(now)
        if (fresh) lastNotifyAt = now
        return fresh
    }

    private fun ready(now: Long): Boolean {
        val notify = cooling
        if (notify) {
            usedAt?.let { observedCooldownMillis = (now - it).coerceAtLeast(0L) }
            lastNotifyAt = now
        }
        cooling = false
        cooldownObserved = false
        usedAt = null
        readyAt = now
        return notify
    }
    fun reset() {
        cooling = false; cooldownObserved = false; ability = null; usedAt = null; readyAt = null
        observedCooldownMillis = null; lastNotifyAt = null
    }

    companion object {
        private val abilities = setOf("Mining Speed Boost", "Pickobulus", "Gemstone Infusion", "Maniac Miner", "Vein Seeker")
        fun durationMillis(value: String): Long? {
            Regex("^(\\d+):(\\d{2})$").matchEntire(value)?.let {
                val minutes = it.groupValues[1].toBigIntegerOrNull() ?: return null
                val seconds = it.groupValues[2].toLongOrNull() ?: return null
                if (seconds !in 0L..59L) return null
                return try {
                    BigDecimal(minutes).multiply(BigDecimal(60_000)).add(BigDecimal.valueOf(seconds * 1_000L))
                        .longValueExact()
                } catch (_: ArithmeticException) {
                    null
                }
            }
            Regex("(?i)^(?:(\\d+)m\\s*)?(?:(\\d+(?:\\.\\d+)?)s)?$").matchEntire(value)?.let {
                val minutesText = it.groupValues[1]
                val secondsText = it.groupValues[2]
                if (minutesText.isEmpty() && secondsText.isEmpty()) return null
                return try {
                    var total = BigDecimal.ZERO
                    if (minutesText.isNotEmpty()) total = total.add(BigDecimal(minutesText).multiply(BigDecimal(60_000)))
                    if (secondsText.isNotEmpty()) total = total.add(BigDecimal(secondsText).multiply(BigDecimal(1_000)))
                    total.longValueExact()
                } catch (_: NumberFormatException) {
                    null
                } catch (_: ArithmeticException) {
                    null
                }
            }
            return null
        }
    }
}
