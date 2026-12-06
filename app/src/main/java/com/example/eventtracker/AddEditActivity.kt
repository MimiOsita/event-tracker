package com.example.eventtracker

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.eventtracker.models.EventModel
import timber.log.Timber
import android.net.Uri
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent


class AddEditActivity : AppCompatActivity() {

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var dateInput: EditText
    private lateinit var timeInput: EditText
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText
    private lateinit var imagePreview: ImageView

    private var editingId: Long? = null
    private var selectedImageUri: Uri? = null
    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_edit)

        titleInput = findViewById(R.id.titleInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        dateInput = findViewById(R.id.dateInput)
        timeInput = findViewById(R.id.timeInput)
        xInput = findViewById(R.id.xInput)
        yInput = findViewById(R.id.yInput)
        imagePreview = findViewById(R.id.imageView)

        findViewById<Button>(R.id.selectImageButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        findViewById<Button>(R.id.confirmLocation).setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)

            val lat = xInput.text.toString().toDoubleOrNull()
            val lon = yInput.text.toString().toDoubleOrNull()
            if (lat != null && lon != null) {
                intent.putExtra("latitude", lat)
                intent.putExtra("longitude", lon)
            }

            intent.putExtra("title", titleInput.text.toString().trim())
            mapPicker.launch(intent)
        }

        val saveButton = findViewById<Button>(R.id.saveButton)
        val cancelButton = findViewById<Button>(R.id.cancelButton)

        editingId = intent.getLongExtra("id", -1L)
            .takeIf { it != -1L }

        if (editingId != null) {
            findViewById<TextView>(R.id.formTitle).text = "Edit Event"
            loadExistingEvent(editingId!!)
        }

        saveButton.setOnClickListener {
            saveEvent()
        }

        cancelButton.setOnClickListener {
            finish()
        }
    }

    val imagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {

                }

                selectedImageUri = uri
                imagePreview.setImageURI(uri)
            }
        }

    val mapPicker =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data ?: return@registerForActivityResult
                selectedLatitude = data.getDoubleExtra("latitude", 0.0)
                selectedLongitude = data.getDoubleExtra("longitude", 0.0)

                selectedLatitude?.let {
                    xInput.setText(it.toString())
                }

                selectedLongitude?.let {
                    yInput.setText(it.toString())
                }
            }
        }

    private fun loadExistingEvent(id: Long) {
        val event = AppData.events.findOne(id)

        if (event == null) {
            Toast.makeText(
                this,
                "Event not found",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        titleInput.setText(event.title)
        descriptionInput.setText(event.description)
        dateInput.setText(event.date)
        timeInput.setText(event.time)
        xInput.setText(event.x.toString())
        yInput.setText(event.y.toString())

        selectedImageUri = event.imageUri?.let { Uri.parse(it) }

        if (selectedImageUri != null) {
            imagePreview.setImageURI(selectedImageUri)
        } else {
            imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun saveEvent() {
        val title = titleInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val date = dateInput.text.toString().trim()
        val time = timeInput.text.toString().trim()

        if (title.isEmpty()) {
            titleInput.error = "Name is required"
            return
        }

        val x = xInput.text.toString().toDoubleOrNull()
        if (x == null) {
            xInput.error = "Enter a valid number"
            return
        }

        val y = yInput.text.toString().toDoubleOrNull()
        if (y == null) {
            yInput.error = "Enter a valid number"
            return
        }
        try {

            if (editingId == null) {
                val event = EventModel(
                    title = title,
                    description = description,
                    date = date,
                    time = time,
                    x = x,
                    y = y,
                    imageUri = selectedImageUri?.toString()
                )

                AppData.events.create(event)
                Timber.i("Created event id=${event.id}, title=${event.title}")
                Toast.makeText(
                    this,
                    "Event created",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val event = EventModel(
                    id = editingId!!,
                    title = title,
                    description = description,
                    date = date,
                    time = time,
                    x = x,
                    y = y,
                    imageUri = selectedImageUri?.toString()
                )

                AppData.events.update(event)
                Timber.d("Editing event id=${event.id}, title=${event.title}")
                Toast.makeText(
                    this,
                    "Event updated",
                    Toast.LENGTH_SHORT
                ).show()
            }

            finish()
        } catch (e: IllegalArgumentException) {
            Toast.makeText(
                this,
                e.message ?: "Please check the entered values.",
                Toast.LENGTH_LONG
            ).show()


        }
    }
}