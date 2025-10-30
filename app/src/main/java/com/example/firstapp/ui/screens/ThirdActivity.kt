package com.example.firstapp.ui.screens

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.example.firstapp.R

class ThirdActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_third)

        val noteTitleInput = findViewById<EditText>(R.id.noteTitleInput)
        val noteTextInput = findViewById<EditText>(R.id.noteTextInput)
        val saveNoteButton = findViewById<Button>(R.id.saveNoteButton)

        saveNoteButton.setOnClickListener {
            val title = noteTitleInput.text.toString()
            val text = noteTextInput.text.toString()

            if (title.isBlank()) {
                noteTitleInput.error = "Заголовок обязателен"
            } else {
                val resultIntent = Intent()
                resultIntent.putExtra("noteTitle", title)
                resultIntent.putExtra("noteText", text)
                setResult(RESULT_OK, resultIntent)
                finish()
            }
        }
    }
}
