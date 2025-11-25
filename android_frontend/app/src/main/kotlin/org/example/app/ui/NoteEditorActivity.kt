package org.example.app.ui

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.transition.platform.MaterialSharedAxis
import org.example.app.R
import org.example.app.model.Note
import org.example.app.viewmodel.NoteViewModel
import org.example.app.viewmodel.NoteViewModelFactory

// PUBLIC_INTERFACE
class NoteEditorActivity : ComponentActivity() {
    /**
     * Screen to create a new note or edit an existing note.
     * Extras:
     * - EXTRA_NOTE_ID: Long? for editing a note. If absent, creates a new note.
     * Actions:
     * - Save via toolbar action, Delete via toolbar action (only for existing notes).
     * Returns: None; updates are persisted locally.
     */
    private val viewModel: NoteViewModel by viewModels {
        NoteViewModelFactory(application)
    }

    private var currentNoteId: Long? = null
    private lateinit var titleEdit: EditText
    private lateinit var contentEdit: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_note_editor)

        setupTransitions()

        val toolbar = findViewById<MaterialToolbar>(R.id.topAppBar)
        setActionBar(toolbar)
        actionBar?.setDisplayHomeAsUpEnabled(true)

        titleEdit = findViewById(R.id.editTitle)
        contentEdit = findViewById(R.id.editContent)

        currentNoteId = intent.getLongExtra(EXTRA_NOTE_ID, -1L).let { if (it == -1L) null else it }

        if (currentNoteId != null) {
            actionBar?.title = getString(R.string.edit_note)
            viewModel.getNote(currentNoteId!!).observe(this) { note ->
                if (note != null) {
                    titleEdit.setText(note.title)
                    contentEdit.setText(note.content)
                }
            }
        } else {
            actionBar?.title = getString(R.string.new_note)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_editor, menu)
        val deleteItem = menu.findItem(R.id.action_delete)
        deleteItem.isVisible = currentNoteId != null
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finishWithTransition()
                true
            }
            R.id.action_save -> {
                saveNote()
                true
            }
            R.id.action_delete -> {
                currentNoteId?.let { id ->
                    viewModel.getNoteOnce(id) { note ->
                        note?.let { viewModel.delete(it) }
                        Toast.makeText(this, R.string.note_deleted, Toast.LENGTH_SHORT).show()
                        finishWithTransition()
                    }
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun saveNote() {
        val title = titleEdit.text.toString().trim()
        val content = contentEdit.text.toString().trim()

        if (title.isEmpty() && content.isEmpty()) {
            Toast.makeText(this, R.string.validation_empty, Toast.LENGTH_SHORT).show()
            return
        }

        if (currentNoteId == null) {
            viewModel.insert(Note(title = title.ifEmpty { getString(R.string.untitled) }, content = content))
            Toast.makeText(this, R.string.note_saved, Toast.LENGTH_SHORT).show()
        } else {
            viewModel.update(Note(id = currentNoteId!!, title = title.ifEmpty { getString(R.string.untitled) }, content = content))
            Toast.makeText(this, R.string.note_updated, Toast.LENGTH_SHORT).show()
        }
        finishWithTransition()
    }

    private fun finishWithTransition() {
        finish()
        overridePendingTransition(R.anim.fade_in, R.anim.slide_out_right)
    }

    private fun setupTransitions() {
        val enter = MaterialSharedAxis(MaterialSharedAxis.X, true)
        val returnT = MaterialSharedAxis(MaterialSharedAxis.X, false)
        window.enterTransition = enter
        window.returnTransition = returnT
    }

    companion object {
        const val EXTRA_NOTE_ID = "extra_note_id"
    }
}
