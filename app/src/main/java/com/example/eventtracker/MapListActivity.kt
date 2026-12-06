package com.example.eventtracker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.eventtracker.models.EventModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker

class MapListActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var txtTitle: TextView
    private lateinit var txtDescription: TextView
    private lateinit var imgPlace: ImageView
    private lateinit var editButton: Button

    private var selectedEvent: EventModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = "EventTracker/1.0 (SETU student project)"
        setContentView(R.layout.activity_map_list)

        mapView = findViewById(R.id.mapList)
        txtTitle = findViewById(R.id.mapTitleText)
        txtDescription = findViewById(R.id.mapDescText)
        imgPlace = findViewById(R.id.mapImageView)
        editButton = findViewById(R.id.mapEditButton)

        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.overlays.add(CopyrightOverlay(this))

        findViewById<Button>(R.id.mapBackButton).setOnClickListener {
            finish()
        }

        editButton.isEnabled = false
        editButton.setOnClickListener {
            val event = selectedEvent ?: return@setOnClickListener
            val intent = Intent(this, AddEditActivity::class.java)
            intent.putExtra("id", event.id)
            startActivity(intent)
        }
    }

    private fun loadMarkers() {
        mapView.overlays.removeAll { it is Marker }
        val events = AppData.events.findAll()

        if (events.isEmpty()) {
            txtTitle.text = "No events yet"
            txtDescription.text = "Add an event to see it on the map"
            imgPlace.setImageDrawable(null)
            editButton.isEnabled = false
            mapView.controller.setZoom(12.0)
            mapView.controller.setCenter(GeoPoint(52.245954, -7.139539))
            mapView.invalidate()
            return
        }

        events.forEach { event ->
            val marker = Marker(mapView)
            marker.position = GeoPoint(event.x, event.y)
            marker.title = event.title
            marker.snippet = event.description
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

            marker.setOnMarkerClickListener { _, _ ->
                displayEvent(event)
                true
            }

            mapView.overlays.add(marker)
        }

        zoomToShowAll(events)

        selectedEvent?.let { old ->
            val updated = AppData.events.findOne(old.id)
            if (updated != null) displayEvent(updated)
        }

        mapView.invalidate()
    }

    private fun zoomToShowAll(events: List<EventModel>) {
        val points = events.map { GeoPoint(it.x, it.y) }

        if (points.size == 1) {
            mapView.controller.setZoom(15.0)
            mapView.controller.setCenter(points[0])
        } else {
            val box = BoundingBox.fromGeoPoints(points)
            mapView.post {
                mapView.zoomToBoundingBox(box, false, 100)
            }
        }
    }

    private fun displayEvent(event: EventModel) {
        selectedEvent = event
        editButton.isEnabled = true
        txtTitle.text = event.title
        txtDescription.text = event.description

        if (event.imageUri != null) {
            imgPlace.setImageURI(Uri.parse(event.imageUri))
        } else {
            imgPlace.setImageDrawable(null)
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        loadMarkers()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }
}