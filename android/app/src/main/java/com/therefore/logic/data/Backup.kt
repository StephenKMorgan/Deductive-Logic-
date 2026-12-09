package com.therefore.logic.data

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.room.withTransaction
import com.therefore.logic.AppContainer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * A backup file with everything the app keeps: every finished puzzle, finished lessons, the proof in progress, settings
 * and Games scores. Used to move to a new phone (Settings → Back up / Restore). Restoring replaces what is on this phone.
 */
object Backup {
    const val APP = "therefore"
    const val VERSION = 1

    /** One saved setting, with its type so it can be put back exactly. */
    @Serializable
    data class Pref(val type: String, val value: String)

    @Serializable
    data class File(
        /** Always "therefore" in a real backup, so other apps' files (and plain JSON) are refused. */
        val app: String = "",
        val version: Int = VERSION,
        val exportedAt: Long = 0,
        val attempts: List<Attempt> = emptyList(),
        val lessons: List<LessonDone> = emptyList(),
        /** The proof in progress (its own JSON), if any. */
        val savedGame: String? = null,
        val settings: Map<String, Pref> = emptyMap(),
        val games: Map<String, Pref> = emptyMap(),
    )

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true; encodeDefaults = true }

    fun dump(p: Preferences): Map<String, Pref> = p.asMap().mapNotNull { (k, v) ->
        val type = when (v) { is Boolean -> "bool"; is Int -> "int"; is Long -> "long"; is Float -> "float"; is String -> "string"; else -> null }
        type?.let { k.name to Pref(it, v.toString()) }
    }.toMap()

    fun restore(p: MutablePreferences, prefs: Map<String, Pref>) {
        p.clear()
        for ((name, pref) in prefs) when (pref.type) {
            "bool" -> p[booleanPreferencesKey(name)] = pref.value.toBoolean()
            "int" -> pref.value.toIntOrNull()?.let { p[intPreferencesKey(name)] = it }
            "long" -> pref.value.toLongOrNull()?.let { p[longPreferencesKey(name)] = it }
            "float" -> pref.value.toFloatOrNull()?.let { p[floatPreferencesKey(name)] = it }
            "string" -> p[stringPreferencesKey(name)] = pref.value
        }
    }

    suspend fun export(c: AppContainer, now: Long = System.currentTimeMillis()): String = json.encodeToString(File.serializer(), File(
        app = APP,
        exportedAt = now,
        attempts = c.db.attempts().list(),
        lessons = c.db.lessons().list(),
        savedGame = c.db.savedGame().get()?.json,
        settings = c.settings.exportPrefs(),
        games = c.games.exportPrefs(),
    ))

    /** Reads a backup file; null if it isn't one. */
    fun parse(text: String): File? = runCatching { json.decodeFromString(File.serializer(), text) }.getOrNull()?.takeIf { it.app == APP }

    /** Replaces everything on this phone with the backup. */
    suspend fun restore(c: AppContainer, f: File) {
        c.db.withTransaction {
            c.db.attempts().clear()
            c.db.lessons().clear()
            c.db.savedGame().clear()
            c.db.attempts().insertAll(f.attempts.map { it.copy(id = 0) })
            c.db.lessons().markAll(f.lessons)
            f.savedGame?.let { c.db.savedGame().put(SavedGame(0, it)) }
        }
        c.settings.importPrefs(f.settings)
        c.games.importPrefs(f.games)
    }
}
