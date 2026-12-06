package com.example.eventtracker.models

import com.google.gson.GsonBuilder
import java.util.concurrent.atomic.AtomicLong
import com.google.gson.reflect.TypeToken
import java.io.File

class EventMemStore(private val file: File) {

    private val events = ArrayList<EventModel>()
    private val lastId = AtomicLong(0L)
    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    init {
        load()
    }

    fun findAll(): List<EventModel> {
        return events
    }

    fun create(event: EventModel) {
        event.validate()
        event.id = lastId.incrementAndGet()
        events.add(event)
        save()
    }

    fun update(event: EventModel): Boolean {
        event.validate()
        val foundEvent = findOne(event.id)
        return if (foundEvent != null) {
            foundEvent.title = event.title
            foundEvent.description = event.description
            foundEvent.date = event.date
            foundEvent.time = event.time
            foundEvent.x = event.x
            foundEvent.y = event.y
            foundEvent.imageUri = event.imageUri
            save()

            true
        } else {
            false
        }
    }

    fun delete(id: Long): Boolean {
        val foundEvent = findOne(id)
        return if (foundEvent != null) {
            events.remove(foundEvent)
            save()

            true
        } else {
            false
        }
    }

    fun findOne(id: Long): EventModel? {
        return events.find { e -> e.id == id }
    }

    private fun load() {
        if (!file.exists())
            return

        val type = object : TypeToken<ArrayList<EventModel>>() {}.type
        val loaded: ArrayList<EventModel> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()

        events.clear()
        events.addAll(loaded)
        lastId.set(events.maxOfOrNull { it.id } ?: 0L)
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(events))
    }
}