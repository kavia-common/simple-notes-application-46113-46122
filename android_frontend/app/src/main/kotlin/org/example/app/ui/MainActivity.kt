package org.example.app.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.transition.platform.MaterialSharedAxis
import org.example.app.R
import org.example.app.viewmodel.NoteViewModel
import org.example.app.viewmodel.NoteViewModelFactory

// PUBLIC_INTERFACE
class MainActivity : ComponentActivity() {
    /**
     * Entry point activity that shows the list of notes with a Floating Action Button to add a new note.
     * Tapping a note opens NoteEditorActivity for editing. Supports delete via long-press.
     */
    private val viewModel: NoteViewModel by viewModels {
        NoteViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notes_list)

        setupTransitions()

        val recyclerView = findViewById<RecyclerView>(R.id.notesRecycler)
        val fab = findViewById<FloatingActionButton>(R.id.fabAdd)

        val adapter = NotesAdapter(
            onClick = { note ->
                val intent = Intent(this, NoteEditorActivity::class.java)
                intent.putExtra(NoteEditorActivity.EXTRA_NOTE_ID, note.id)
                startActivity(intent)
                overridePendingTransition(R.anim.slide_in_right, R.anim.fade_out)
            },
            onLongClick = { note ->
                viewModel.delete(note)
                true
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        recyclerView.addItemDecoration(
            DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        )

        viewModel.allNotes.observe(this) { notes ->
            adapter.submitList(notes)
            val empty = findViewById<android.view.View>(R.id.emptyState)
            empty.visibility = if (notes.isNullOrEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }

        fab.setOnClickListener {
            val intent = Intent(this, NoteEditorActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.fade_out)
        }
    }

    private fun setupTransitions() {
        val enter = MaterialSharedAxis(MaterialSharedAxis.Z, true)
        val returnT = MaterialSharedAxis(MaterialSharedAxis.Z, false)
        window.enterTransition = enter
        window.returnTransition = returnT
    }
}
