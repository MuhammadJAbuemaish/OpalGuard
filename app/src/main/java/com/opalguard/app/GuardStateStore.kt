package com.opalguard.app

import android.content.Context

enum class LockMode { NONE, TIMED, PERMANENT }
class GuardStateStore(context: Context) {
    private val prefs = context.getSharedPreferences("guard_state", Context.MODE_PRIVATE)
    fun mode(): LockMode = runCatching { LockMode.valueOf(prefs.getString("lock_mode", "NONE")!!) }.getOrDefault(LockMode.NONE)
    fun unlockAt(): Long = prefs.getLong("unlock_at_ms", 0L)
    fun lockFor(durationMs: Long, now: Long = System.currentTimeMillis()) { prefs.edit().putString("lock_mode", "TIMED").putLong("unlock_at_ms", now + durationMs).apply() }
    fun lockPermanent() { prefs.edit().putString("lock_mode", "PERMANENT").putLong("unlock_at_ms", 0L).apply() }
    fun unlock(now: Long = System.currentTimeMillis()): Boolean { if (mode() == LockMode.PERMANENT || (mode() == LockMode.TIMED && now < unlockAt())) return false; prefs.edit().putString("lock_mode", "NONE").putLong("unlock_at_ms", 0L).apply(); return true }
    fun isLocked(now: Long = System.currentTimeMillis()): Boolean = mode() == LockMode.PERMANENT || (mode() == LockMode.TIMED && now < unlockAt())
    fun remaining(now: Long = System.currentTimeMillis()): String { val hours = (unlockAt() - now).coerceAtLeast(0L) / 3_600_000L; val days = hours / 24; return if (days > 0) "$days يوم و${hours % 24} ساعة" else "$hours ساعة" }
}
