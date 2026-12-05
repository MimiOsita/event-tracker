package com.example.eventtracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.eventtracker.main.deleteEvent
import com.example.eventtracker.models.EventModel
import timber.log.Timber
import android.app.AlertDialog

class EventListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EventAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_mark_list)

        recyclerView = findViewById(R.id.marksRecyclerView)

        adapter = EventAdapter(
            events = AppData.events.findAll(),
            onEdit = { event -> editEvent(event) },
            onDelete = { event -> showDeleteConfirmationDialog(event) }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        val returnButton = findViewById<Button>(R.id.returnButton)
        returnButton.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            adapter.updateEvents(AppData.events.findAll())
        }
    }

    private fun editEvent(event: EventModel) {
        val intent = Intent(this, AddEditActivity::class.java)
        intent.putExtra("id", event.id)
        startActivity(intent)
    }

    private fun showDeleteConfirmationDialog(event: EventModel) {
        AlertDialog.Builder(this)
            .setTitle("Delete this event?")
            .setMessage("Are you sure you want to delete ${event.title}?")
            .setPositiveButton("Delete") { _, _ ->
                Timber.i("Deleted event id=${event.id}, title=${event.title}")
                AppData.events.delete(event.id)
                adapter.updateEvents(AppData.events.findAll())
            }
            .setNegativeButton("Cancel", null)
            .show()

    }
}