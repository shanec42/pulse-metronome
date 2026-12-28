package com.austinlinux.pulsemetronome.engine

const val MAX_BPM_CHANGE_PER_UPDATE: Double = 2.0

/** Caps metronome_bpm change per update, per spec Rate Limiting section. */
class BpmRateLimiter(private val maxChangePerUpdate: Double = MAX_BPM_CHANGE_PER_UPDATE) {
    private var current: Double? = null

    fun update(target: Double): Double {
        val prev = current
        val next = if (prev == null) {
            target
        } else if (Math.abs(target - prev) <= maxChangePerUpdate) {
            // Return target itself when within the cap, so SessionEngine's target_reached
            // exact-equality check against config.targetBpm fires on the first in-cap update.
            // (prev + (target - prev) would also be exact here: for doubles within a factor
            // of 2 of each other the subtraction is exact, so this is clarity, not a fix.)
            target
        } else {
            val delta = (target - prev).coerceIn(-maxChangePerUpdate, maxChangePerUpdate)
            prev + delta
        }
        current = next
        return next
    }

    fun currentValue(): Double? = current

    fun reset() { current = null }

    /** Used when starting BPM is established without going through the update cap. */
    fun seed(value: Double) { current = value }
}
