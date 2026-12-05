package com.example.eventtracker

import com.example.eventtracker.models.EventMemStore
import android.content.Context
import java.io.File

object AppData {
    lateinit var events: EventMemStore
        private set

    fun initialize(context: Context) {
        val file = File(
            context.filesDir,
            "event_list.json"
        )

        events = EventMemStore(file)
    }
}