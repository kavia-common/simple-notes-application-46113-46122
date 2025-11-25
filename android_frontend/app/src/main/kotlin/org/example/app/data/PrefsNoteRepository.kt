package org.example.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import org.example.app.model.Note
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicLong

/**
 * Simple local persistence using SharedPreferences with a JSON array.
 * Not intended for large datasets but sufficient for a basic notes app.
 */
class PrefsNoteRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val liveData = MutableLiveData<List<Note>>()
    private val idGen = AtomicLong(0L)

    init {
        val loaded = loadFromPrefs()
        idGen.set(loaded.maxOfOrNull { it.id } ?: 0L)
        liveData.value = loaded
    }

    fun getAll(): LiveData<List<Note>> = liveData

    fun getById(id: Long): LiveData<Note?> {
        val ld = MutableLiveData<Note?>()
        ld.value = liveData.value?.firstOrNull { it.id == id }
        return ld
    }

    fun insert(note: Note) {
        val nextId = idGen.incrementAndGet()
        val newNote = note.copy(id = nextId)
        val updated = (liveData.value.orEmpty() + newNote)
        saveAndEmit(updated)
    }

    fun update(note: Note) {
        val updated = liveData.value.orEmpty().map { if (it.id == note.id) note else it }
        saveAndEmit(updated)
    }

    fun delete(note: Note) {
        val updated = liveData.value.orEmpty().filterNot { it.id == note.id }
        saveAndEmit(updated)
    }

    private fun saveAndEmit(list: List<Note>) {
        liveData.value = list.sortedByDescending { it.id }
        saveToPrefs(liveData.value!!)
    }

    private fun loadFromPrefs(): List<Note> {
        val json = prefs.getString(KEY_NOTES, "[]") ?: "[]"
        val arr = JSONArray(json)
        val result = mutableListOf<Note>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            result.add(
                Note(
                    id = obj.optLong("id", 0L),
                    title = obj.optString("title", ""),
                    content = obj.optString("content", "")
                )
            )
        }
        return result
    }

    private fun saveToPrefs(list: List<Note>) {
        val arr = JSONArray()
        list.forEach {
            val o = JSONObject()
            o.put("id", it.id)
            o.put("title", it.title)
            o.put("content", it.content)
            arr.put(o)
        }
        prefs.edit().putString(KEY_NOTES, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "ocean_notes_prefs"
        private const val KEY_NOTES = "notes"
    }
}
