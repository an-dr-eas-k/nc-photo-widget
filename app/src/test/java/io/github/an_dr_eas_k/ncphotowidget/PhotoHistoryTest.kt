package io.github.an_dr_eas_k.ncphotowidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class PhotoHistoryTest {
    /** Returns the given indices in order instead of random ones. */
    private class Picks(vararg val indices: Int) : Random() {
        private var i = 0
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int) = indices[i++]
    }

    private val known = longArrayOf(1, 2, 3, 4, 5)

    @Test
    fun nextOnEmptyListReturnsNull() {
        val h = PhotoHistory()
        assertNull(h.next(LongArray(0)))
        assertNull(h.current)
    }

    @Test
    fun nextAppendsAndBecomesCurrent() {
        val h = PhotoHistory(random = Random(1))
        val id = h.next(known)
        assertEquals(id, h.current)
        assertEquals(listOf(id), h.ids)
    }

    @Test
    fun previousThenNextReplaysHistory() {
        val h = PhotoHistory(listOf(1, 2, 3), pos = 2)
        assertEquals(2L, h.previous())
        assertEquals(1L, h.previous())
        assertEquals(1L, h.previous())
        assertEquals(2L, h.next(known))
        assertEquals(3L, h.next(known))
        assertEquals(listOf(1L, 2L, 3L), h.ids)
    }

    @Test
    fun nextAvoidsRepeatingTheLastPhoto() {
        val h = PhotoHistory(listOf(1), random = Picks(0, 0, 1))
        assertEquals(2L, h.next(longArrayOf(1, 2)))
    }

    @Test
    fun singlePhotoMayRepeat() {
        val h = PhotoHistory(listOf(7))
        assertEquals(7L, h.next(longArrayOf(7)))
    }

    @Test
    fun historyIsCappedBehind() {
        val h = PhotoHistory()
        for (id in 1L..40L) h.show(id)
        assertEquals(PhotoHistory.WINDOW + 1, h.ids.size)
        assertEquals(40L, h.current)
        assertEquals(25L, h.ids.first())
    }

    @Test
    fun dropCurrentKeepsPositionValid() {
        val h = PhotoHistory(listOf(1, 2, 3), pos = 2)
        h.dropCurrent()
        assertEquals(2L, h.current)
        h.dropCurrent()
        h.dropCurrent()
        assertNull(h.current)
        assertEquals(0, h.pos)
    }

    @Test
    fun fillAheadPlacesCurrentInTheMiddle() {
        val h = PhotoHistory(random = Random(3))
        for (id in 1L..20L) h.show(id)
        h.fillAhead(known)
        assertEquals(PhotoHistory.WINDOW, h.ahead.size)
        assertEquals(2 * PhotoHistory.WINDOW + 1, h.ids.size)
        assertEquals(20L, h.current)
    }

    @Test
    fun walkingForwardKeepsTheWindowFilled() {
        val h = PhotoHistory(random = Random(3))
        h.show(1)
        h.fillAhead(known)
        val upcoming = h.ahead
        assertEquals(upcoming[0], h.next(known))
        assertEquals(upcoming[1], h.next(known))
        h.fillAhead(known)
        assertEquals(PhotoHistory.WINDOW, h.ahead.size)
        assertEquals(upcoming.drop(2), h.ahead.take(upcoming.size - 2))
    }

    @Test
    fun previousDropsTheFarthestAheadOnceWindowIsFull() {
        val h = PhotoHistory(random = Random(3))
        for (id in 1L..20L) h.show(id)
        h.fillAhead(known)
        repeat(3) { h.previous() }
        assertEquals(PhotoHistory.WINDOW, h.ahead.size)
        assertEquals(17L, h.current)
    }

    @Test
    fun forgetRemovesAheadEntriesAndKeepsPosition() {
        val h = PhotoHistory(listOf(1, 2, 3, 4, 3), pos = 2)
        h.forget(3)
        assertEquals(listOf(1L, 2L, 3L, 4L), h.ids)
        assertEquals(3L, h.current)
        h.forget(1)
        assertEquals(listOf(2L, 3L, 4L), h.ids)
        assertEquals(3L, h.current)
    }

    @Test
    fun fillAheadOnEmptyListDoesNothing() {
        val h = PhotoHistory(listOf(1), pos = 0)
        h.fillAhead(LongArray(0))
        assertEquals(listOf(1L), h.ids)
    }
}
