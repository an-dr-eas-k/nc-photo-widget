package io.github.an_dr_eas_k.ncphotowidget

import kotlin.random.Random

/**
 * Back/forward history of shown photo ids. The current photo sits in the middle of a window: up to [WINDOW] photos
 * lie behind it and, once [fillAhead] has run, [WINDOW] already chosen ones ahead of it.
 */
class PhotoHistory(
    ids: List<Long> = emptyList(),
    pos: Int = 0,
    private val random: Random = Random.Default,
) {
    val ids: List<Long> get() = entries
    var pos = pos
        private set

    private val entries = ids.toMutableList()

    val current: Long? get() = entries.getOrNull(pos)

    /** The photos after the current one, nearest first. */
    val ahead: List<Long> get() = if (pos + 1 < entries.size) entries.subList(pos + 1, entries.size).toList() else emptyList()

    /** Moves forward in the history, or appends a new photo from [known] at its end. */
    fun next(known: LongArray): Long? {
        if (pos >= entries.size - 1) {
            entries.add(upcoming(known, entries.lastOrNull()) ?: return null)
            pos = entries.size - 1
        } else {
            pos++
        }
        trim()
        return current
    }

    fun previous(): Long? {
        pos = (pos - 1).coerceAtLeast(0)
        trim()
        return current
    }

    /** Appends [id] and makes it the current entry. */
    fun show(id: Long) {
        entries.add(id)
        pos = entries.size - 1
        trim()
    }

    /** Removes the current entry, e.g. when the file no longer exists on the server. */
    fun dropCurrent() {
        if (pos in entries.indices) entries.removeAt(pos)
        pos = pos.coerceAtMost(entries.size - 1).coerceAtLeast(0)
    }

    /** Removes every entry of [id] except the current one, e.g. a photo that cannot be downloaded. */
    fun forget(id: Long) {
        for (i in entries.indices.reversed()) {
            if (i == pos || entries[i] != id) continue
            entries.removeAt(i)
            if (i < pos) pos--
        }
    }

    /** Chooses photos from [known] until [WINDOW] of them lie ahead of the current one. */
    fun fillAhead(known: LongArray) {
        while (entries.size - 1 - pos < WINDOW) entries.add(upcoming(known, entries.lastOrNull()) ?: return)
    }

    /** A random photo avoiding [last]. */
    private fun upcoming(known: LongArray, last: Long?): Long? {
        if (known.isEmpty()) return null
        var id = known.random(random)
        repeat(5) { if (known.size > 1 && id == last) id = known.random(random) }
        return id
    }

    private fun trim() {
        while (pos > WINDOW) {
            entries.removeAt(0)
            pos--
        }
        while (entries.size - 1 - pos > WINDOW) entries.removeAt(entries.size - 1)
    }

    companion object {
        /** How many photos are kept on each side of the current one. */
        const val WINDOW = 15
    }
}
