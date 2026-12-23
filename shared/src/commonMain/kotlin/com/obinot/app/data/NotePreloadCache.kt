package com.obinot.app.data

import com.obinot.app.data.providers.PlatformLock
import com.obinot.app.data.providers.synchronized

/** Caché en memoria de las notas visibles para abrir cualquier nota al instante. */
object NotePreloadCache {
    private const val MAX = 64
    private val lock = PlatformLock()
    private val notes = LinkedHashMap<Int, NoteEntity>()

    fun putAll(items: List<NoteEntity>) = lock.synchronized {
        items.forEach { n ->
            notes.remove(n.id)
            notes[n.id] = n
        }
        while (notes.size > MAX) {
            val eldest = notes.keys.firstOrNull() ?: break
            notes.remove(eldest)
        }
    }

    fun get(id: Int): NoteEntity? = lock.synchronized { notes[id] }

    fun clear() = lock.synchronized { notes.clear() }
}
