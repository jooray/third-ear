package app.thirdear.whitenoise

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.thirdear.actions.ActionStore
import app.thirdear.actions.Destination
import app.thirdear.actions.RecordAction
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config as RConfig

/** A group upgraded by ReInit (MarmotKit 0.24) gets a new id; Third Ear's own state follows it. */
@RunWith(RobolectricTestRunner::class)
@RConfig(sdk = [34])
class GroupMovesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `only ids that left the list and that MDK names differently move`() = runTest {
        val lookup = mapOf("old" to "new", "same" to "same")
        val moves = GroupMoves.successors(setOf("old", "same", "gone", "listed"), setOf("listed", "new")) { lookup[it] }
        assertEquals(mapOf("old" to "new"), moves)
    }

    @Test
    fun `settings, messages and lines move to the successor`() = runTest {
        GroupSettingsStore(context).put("old", GroupSettings(replies = ReplyMode.OFF))
        IncomingStore(context).add(IncomingMessage("m1", "old", "Family", "s", null, "hi", 1L))
        ActionStore(context).save(listOf(RecordAction(id = "fam", name = "Family", destination = Destination.WHITE_NOISE, groupId = "old")))

        assertTrue("old" in GroupMoves.knownIds(context))
        GroupMoves.move(context, "old", "new")

        assertEquals(ReplyMode.OFF, GroupSettingsStore(context).get("new").replies)
        assertTrue("old" !in GroupSettingsStore(context).ids())
        assertEquals(setOf("new"), IncomingStore(context).groupIds())
        assertEquals("new", ActionStore(context).get("fam")?.groupId)
        assertTrue("old" !in GroupMoves.knownIds(context))
    }

    @Test
    fun `the successor's own settings are kept`() {
        GroupSettingsStore(context).put("old", GroupSettings(replies = ReplyMode.OFF))
        GroupSettingsStore(context).put("new", GroupSettings(replies = ReplyMode.VOICE_AND_TEXT))
        GroupMoves.move(context, "old", "new")
        assertEquals(ReplyMode.VOICE_AND_TEXT, GroupSettingsStore(context).get("new").replies)
    }
}
