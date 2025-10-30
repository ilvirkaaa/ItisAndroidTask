package com.example.firstapp.ui.screens

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.firstapp.R

class SecondActivity : AppCompatActivity() {

    private val notes = ArrayList<String>()
    private lateinit var notesAdapter: ArrayAdapter<String>

    private val addNoteLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val noteTitle = data?.getStringExtra("noteTitle")
            val noteText = data?.getStringExtra("noteText")
            if (noteTitle != null && noteText != null) {
                notes.add("$noteTitle: $noteText")
                notesAdapter.notifyDataSetChanged()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        val email = intent.getStringExtra("email")
        val emailTextView = findViewById<TextView>(R.id.emailTextView)
        emailTextView.text = email

        val notesList = findViewById<ListView>(R.id.notesList)
        notesAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, notes)
        notesList.adapter = notesAdapter

        val addNoteButton = findViewById<Button>(R.id.addNoteButton)
        addNoteButton.setOnClickListener {
            val intent = Intent(this, ThirdActivity::class.java)
            addNoteLauncher.launch(intent)
        }
    }
}
