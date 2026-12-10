package com.royal.pokerclub.domain.model

object PokerClockStateMachine {
    fun remainingMillis(snapshot: PokerClockSnapshot, nowMillis: Long): Long =
        if (snapshot.running) ((snapshot.deadlineEpochMillis ?: nowMillis) - nowMillis).coerceAtLeast(0)
        else snapshot.pausedRemainingMillis.coerceAtLeast(0)

    fun setRunning(snapshot: PokerClockSnapshot, running: Boolean, nowMillis: Long): PokerClockSnapshot {
        if (snapshot.levels.isEmpty() || snapshot.currentIndex !in snapshot.levels.indices) return snapshot.copy(running = false, deadlineEpochMillis = null)
        return if (running) snapshot.copy(
            running = true,
            deadlineEpochMillis = nowMillis + snapshot.pausedRemainingMillis.coerceAtLeast(0)
        ) else snapshot.copy(
            running = false,
            deadlineEpochMillis = null,
            pausedRemainingMillis = remainingMillis(snapshot, nowMillis)
        )
    }

    fun adjust(snapshot: PokerClockSnapshot, differenceMillis: Long, nowMillis: Long): PokerClockSnapshot =
        if (snapshot.running) snapshot.copy(deadlineEpochMillis = (snapshot.deadlineEpochMillis ?: nowMillis) + differenceMillis)
        else snapshot.copy(pausedRemainingMillis = (snapshot.pausedRemainingMillis + differenceMillis).coerceAtLeast(0))

    fun moveLevel(snapshot: PokerClockSnapshot, difference: Int, nowMillis: Long): PokerClockSnapshot {
        if (snapshot.levels.isEmpty()) return snapshot
        val target = (snapshot.currentIndex + difference).coerceIn(0, snapshot.levels.lastIndex)
        val duration = snapshot.levels[target].durationMinutes * 60_000L
        return snapshot.copy(
            currentIndex = target,
            deadlineEpochMillis = if (snapshot.running) nowMillis + duration else null,
            pausedRemainingMillis = duration
        )
    }

    fun advanceAt(snapshot: PokerClockSnapshot, nowMillis: Long): PokerClockSnapshot {
        if (!snapshot.running || snapshot.levels.isEmpty()) return snapshot
        var index = snapshot.currentIndex.coerceIn(0, snapshot.levels.lastIndex)
        var deadline = snapshot.deadlineEpochMillis ?: return snapshot.copy(running = false)
        while (nowMillis >= deadline && index < snapshot.levels.lastIndex) {
            index += 1
            deadline += snapshot.levels[index].durationMinutes * 60_000L
        }
        if (nowMillis >= deadline && index == snapshot.levels.lastIndex) {
            return snapshot.copy(currentIndex = index, running = false, deadlineEpochMillis = null, pausedRemainingMillis = 0)
        }
        return if (index == snapshot.currentIndex && deadline == snapshot.deadlineEpochMillis) snapshot
        else snapshot.copy(currentIndex = index, deadlineEpochMillis = deadline)
    }
}
