package com.example.jsonposts.util

import android.os.SystemClock
import java.util.concurrent.atomic.AtomicLong

private const val THROTTLE_INTERVAL_MS = 500L

/**
 * Не даём спамить запросами чаще чем раз в [THROTTLE_INTERVAL_MS].
 * Используем монотонные часы — System.currentTimeMillis() может прыгать при синхронизации времени.
 */
class RequestThrottler(
    private val intervalMs: Long = THROTTLE_INTERVAL_MS
) {
    private val lastAcquiredAt = AtomicLong(0L)

    fun tryAcquire(): Boolean {
        val now = SystemClock.elapsedRealtime()
        val prev = lastAcquiredAt.get()
        if (now - prev < intervalMs) return false
        return lastAcquiredAt.compareAndSet(prev, now)
    }

    fun remainingMs(): Long {
        val elapsed = SystemClock.elapsedRealtime() - lastAcquiredAt.get()
        return (intervalMs - elapsed).coerceAtLeast(0L)
    }
}
