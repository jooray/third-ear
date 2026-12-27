package app.thirdear.whitenoise

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReplySpeakerTest {

    @Test
    fun anEngineThatNeverAnswersDoesNotHoldTheQueue() = runBlocking {
        assertFalse(awaitUtterance(CompletableDeferred(), CompletableDeferred(), startMs = 20, totalMs = 5_000))
    }

    @Test
    fun anEngineThatStopsAnsweringMidwayTimesOut() = runBlocking {
        assertFalse(awaitUtterance(CompletableDeferred(Unit), CompletableDeferred(), startMs = 20, totalMs = 50))
    }

    @Test
    fun theReportOfTheEngineIsPassedOn() = runBlocking {
        assertTrue(awaitUtterance(CompletableDeferred(Unit), CompletableDeferred(true), 1_000, 1_000))
        assertFalse(awaitUtterance(CompletableDeferred(), CompletableDeferred(false), 1_000, 1_000))
    }

    @Test
    fun aFailureIsTriedOnceMoreAfterAReset() = runBlocking {
        var resets = 0
        var attempts = 0
        assertTrue(retryOnce({ resets++ }) { ++attempts == 2 })
        assertEquals(1, resets)
        attempts = 0
        assertFalse(retryOnce({ resets++ }) { attempts++; false })
        assertEquals(2, attempts)
    }
}
