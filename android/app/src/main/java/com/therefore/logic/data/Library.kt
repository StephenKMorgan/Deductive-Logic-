package com.therefore.logic.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.therefore.logic.engine.Puzzle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** A proof the learner starred, to replay later. */
@Serializable
data class SavedProof(val courseId: String, val level: Int, val puzzle: Puzzle, val savedAt: Long) {
    val key get() = puzzle.premises.joinToString(",") { it.show() } + "∴" + puzzle.conclusion.show()
}

data class Library(
    val lessons: Set<String> = emptySet(),
    val proofs: List<SavedProof> = emptyList(),
    /** Classes the learner folded on the Learn tab (by code), or unfolded when finished ones start folded. */
    val folded: Set<String>? = null,
)

private val Context.libraryStore: DataStore<Preferences> by preferencesDataStore("library")

/** Bookmarks and Learn-tab layout choices, kept on the phone. */
class LibraryRepository(private val context: Context) {
    private object K {
        val lessons = stringSetPreferencesKey("bookmarked_lessons")
        val proofs = stringSetPreferencesKey("bookmarked_proofs")
        val folded = stringSetPreferencesKey("folded_classes")
    }
    private val json = Json { ignoreUnknownKeys = true }

    val library: Flow<Library> = context.libraryStore.data.map { p ->
        Library(
            p[K.lessons] ?: emptySet(),
            (p[K.proofs] ?: emptySet()).mapNotNull { runCatching { json.decodeFromString<SavedProof>(it) }.getOrNull() }.sortedByDescending { it.savedAt },
            p[K.folded],
        )
    }

    suspend fun toggleLesson(id: String) = context.libraryStore.edit {
        val cur = it[K.lessons] ?: emptySet()
        it[K.lessons] = if (id in cur) cur - id else cur + id
    }

    /** Stars or unstars a proof (the same premises and conclusion count as the same proof). */
    suspend fun toggleProof(proof: SavedProof) = context.libraryStore.edit {
        val cur = it[K.proofs] ?: emptySet()
        val same = cur.filter { s -> runCatching { json.decodeFromString<SavedProof>(s).key == proof.key }.getOrDefault(false) }
        it[K.proofs] = if (same.isNotEmpty()) cur - same.toSet() else cur + json.encodeToString(proof)
    }

    suspend fun setFolded(codes: Set<String>) = context.libraryStore.edit { it[K.folded] = codes }

    suspend fun reset() = context.libraryStore.edit { it.clear() }
}
