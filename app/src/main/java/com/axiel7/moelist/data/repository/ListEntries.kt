package com.axiel7.moelist.data.repository

import kotlinx.coroutines.CompletableJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Keeps the loaded entries of a user list right while changes and list requests overlap.
 *
 * - Changes to one title are sent one at a time, in the order they were started.
 * - A title shows its last confirmed entry with the changes still waiting applied on top, so a
 *   failed change takes away only itself.
 * - A list page can't overwrite or bring back a title that changed after the page was requested.
 *
 * It's the only writer of [list] and [removedIds].
 */
internal class ListEntries<E : Any>(
    private val list: MutableStateFlow<List<E>>,
    private val removedIds: MutableStateFlow<Set<Int>>,
    private val idOf: (E) -> Int,
) {

    /** The moment a list request was made. */
    class Mark(val generation: Int, val revision: Long)

    /** A title with unfinished changes. */
    private inner class Title(var confirmed: E?) {
        val changes = mutableListOf<Change>()

        fun shown(): E? = changes.fold(confirmed) { entry, change -> entry?.let(change.edit) }
    }

    private val lock = Any()

    /** Guarded by [lock], as are [changedAt] and [revision]. */
    private val titles = HashMap<Int, Title>()

    /** The revision at which MAL last confirmed a change to each title. */
    private val changedAt = HashMap<Int, Long>()

    private var revision = 0L

    /** Goes up on each [clear]: changes and requests started before it no longer count. */
    @Volatile
    private var generation = 0

    fun clear() = synchronized(lock) {
        generation++
        titles.clear()
        changedAt.clear()
        list.value = emptyList()
        removedIds.value = emptySet()
    }

    fun holds(id: Int) = list.value.any { idOf(it) == id }

    fun mark(): Mark = synchronized(lock) { Mark(generation, revision) }

    fun isCurrent(mark: Mark) = mark.generation == generation

    /**
     * Starts a change to the title [id] and shows [edit] on its entry right away. The change
     * must end with [Change.saved], [Change.deleted] or [Change.close].
     */
    fun start(id: Int, edit: (E) -> E): Change = synchronized(lock) {
        val title = titles.getOrPut(id) { Title(list.value.find { idOf(it) == id }) }
        val change = Change(id, generation, edit, previous = title.changes.lastOrNull()?.done)
        title.changes += change
        show(id, title.shown())
        change
    }

    inner class Change(
        private val id: Int,
        private val startedIn: Int,
        val edit: (E) -> E,
        private val previous: Job?,
    ) {
        /** Completes when the next change to the same title may be sent. */
        val done: CompletableJob = Job()

        /** False once the list was cleared, so the change must not be sent anymore. */
        val isCurrent get() = startedIn == generation

        /** Waits for the earlier changes to the same title. */
        suspend fun awaitTurn() {
            previous?.join()
        }

        /** MAL saved the change. [transform] turns the last confirmed entry into the new one. */
        fun saved(transform: (E?) -> E?) {
            end { title ->
                title.confirmed = transform(title.confirmed)
                changedAt[id] = ++revision
                removedIds.value -= id
            }
        }

        /** The entry is no longer on MAL. */
        fun deleted() {
            end { title ->
                title.confirmed = null
                changedAt[id] = ++revision
                removedIds.value += id
            }
        }

        /** Undoes the change unless it already ended. Safe to call more than once. */
        fun close() {
            end {}
        }

        private fun end(confirm: (Title) -> Unit) {
            synchronized(lock) {
                val title = titles[id]
                if (isCurrent && title != null && title.changes.remove(this)) {
                    confirm(title)
                    if (title.changes.isEmpty()) titles.remove(id)
                    show(id, title.shown())
                }
            }
            // A change given up while waiting must not let the next one overtake an earlier one
            if (previous == null) done.complete()
            else previous.invokeOnCompletion { done.complete() }
        }
    }

    /** Adds or updates the entries of a list page requested at [mark]. */
    fun addPage(mark: Mark, page: List<E>) = synchronized(lock) {
        if (!isCurrent(mark)) return@synchronized
        val heldIds = list.value.mapTo(HashSet()) { idOf(it) }
        // An outdated entry is only used for a title there's nothing newer about
        val usable = page.distinctBy(idOf).filterNot {
            val id = idOf(it)
            isOutdated(id, mark) && (id in heldIds || id in removedIds.value)
        }
        val entries = usable.mapNotNull { entry ->
            val title = titles[idOf(entry)] ?: return@mapNotNull entry
            title.confirmed = entry
            title.shown()
        }
        val ids = entries.mapTo(HashSet()) { idOf(it) }
        // Loaded entries move to the end, so a full load leaves them in MAL's order
        list.value = list.value.filterNot { idOf(it) in ids } + entries
        removedIds.value -= ids
    }

    /** Drops the entries among [ids] that [matches], unless they changed since [mark]. */
    fun removeMissing(mark: Mark, ids: Set<Int>, matches: (E) -> Boolean) = synchronized(lock) {
        if (!isCurrent(mark)) return@synchronized
        list.value = list.value.filterNot {
            val id = idOf(it)
            id in ids && !isOutdated(id, mark) && matches(it)
        }
    }

    private fun isOutdated(id: Int, mark: Mark) =
        id in titles || (changedAt[id] ?: 0L) > mark.revision

    /** Puts [entry] in the place of the title [id], or takes the title out when it's null. */
    private fun show(id: Int, entry: E?) {
        val current = list.value
        val index = current.indexOfFirst { idOf(it) == id }
        list.value = when {
            entry == null -> if (index == -1) current else current.filterNot { idOf(it) == id }
            index == -1 -> current + entry
            else -> current.toMutableList().also { it[index] = entry }
        }
    }
}
