package com.example.gestiondesnotes

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray

class MainActivity : AppCompatActivity() {

    private lateinit var notesAdapter: ArrayAdapter<String>
    private val notesList = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etNote = findViewById<EditText>(R.id.etNote)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val lvNotes = findViewById<ListView>(R.id.lvNotes)

        loadNotes()

        notesAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, notesList)
        lvNotes.adapter = notesAdapter

        btnAdd.setOnClickListener {
            val text = etNote.text.toString().trim()
            if (text.isNotEmpty()) {
                notesList.add(0, text)
                notesAdapter.notifyDataSetChanged()
                saveNotes()
                etNote.text.clear()
            }
        }

        lvNotes.setOnItemLongClickListener { _, _, position, _ ->
            notesList.removeAt(position)
            notesAdapter.notifyDataSetChanged()
            saveNotes()
            true
        }
    }

    private fun saveNotes() {
        val prefs = getSharedPreferences("gestion_des_notes_prefs", Context.MODE_PRIVATE)
        val jsonArray = JSONArray()
        notesList.forEach { jsonArray.put(it) }
        prefs.edit().putString("notes_json", jsonArray.toString()).apply()
    }

    private fun loadNotes() {
        val prefs = getSharedPreferences("gestion_des_notes_prefs", Context.MODE_PRIVATE)
        val raw = prefs.getString("notes_json", null) ?: return
        val jsonArray = JSONArray(raw)
        notesList.clear()
        for (i in 0 until jsonArray.length()) {
            notesList.add(jsonArray.optString(i))
        }
    }
}
