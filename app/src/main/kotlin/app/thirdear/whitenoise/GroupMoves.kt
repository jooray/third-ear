package app.thirdear.whitenoise

import android.content.Context
import app.thirdear.actions.ActionStore

/**
 * Third Ear's own state follows a group to its successor.
 *
 * Since MarmotKit 0.24 a group whose members all support the post-quantum ciphersuite is
 * upgraded by an MLS ReInit: the successor is a new group with a new id. Once it has joined, the
 * old id leaves the group list and MDK answers for the successor when asked by the old id
 * (AppGroupRecordFfi.successorGroupIdHex: "move host-local state keyed by this id to that one").
 * Third Ear keys reply settings, incoming messages and record actions by group id, so without
 * this a line would keep sending to the retired group and its settings would fall back to the
 * defaults.
 */
object GroupMoves {
    /** Every group id Third Ear keeps state for. */
    fun knownIds(context: Context): Set<String> =
        GroupSettingsStore(context).ids() + IncomingStore(context).groupIds() +
            ActionStore(context).stored().orEmpty().mapNotNull { it.groupId?.takeIf(String::isNotBlank) }

    /**
     * Old id to successor id, for each [known] id that is no longer [listed] and that MDK now
     * reports under another id ([current] returns null for a group it does not know).
     */
    suspend fun successors(known: Set<String>, listed: Set<String>, current: suspend (String) -> String?): Map<String, String> =
        (known - listed).mapNotNull { old -> current(old)?.takeIf { it != old }?.let { old to it } }.toMap()

    fun move(context: Context, old: String, new: String) {
        GroupSettingsStore(context).move(old, new)
        IncomingStore(context).moveGroup(old, new)
        val actions = ActionStore(context)
        val list = actions.stored() ?: return
        if (list.any { it.groupId == old }) actions.save(list.map { if (it.groupId == old) it.copy(groupId = new) else it })
    }
}
