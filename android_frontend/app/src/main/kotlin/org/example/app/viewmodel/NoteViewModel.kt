package org.example.app.viewmodel

import android.app.Application
import androidx.lifecycle.*
import org.example.app.data.PrefsNoteRepository
import org.example.app.model.Note

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PrefsNoteRepository(application.applicationContext)
    val allNotes: LiveData<List<Note>> = repository.getAll()

    fun getNote(id: Long): LiveData<Note?> = repository.getById(id)

    fun getNoteOnce(id: Long, callback: (Note?) -> Unit) {
        val live = repository.getById(id)
        val obs = object : Observer<Note?> {
            override fun onChanged(value: Note?) {
                callback(value)
                live.removeObserver(this)
            }
        }
        live.observeForever(obs)
    }

    fun insert(note: Note) {
        repository.insert(note)
    }

    fun update(note: Note) {
        repository.update(note)
    }

    fun delete(note: Note) {
        repository.delete(note)
    }
}

class NoteViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NoteViewModel::class.java)) {
            return NoteViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
