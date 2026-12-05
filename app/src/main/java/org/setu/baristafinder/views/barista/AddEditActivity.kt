package org.setu.baristafinder.views.barista

import org.setu.baristafinder.R

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.setu.baristafinder.models.BaristaModel

// View for the add/edit screen: sets up the controls and defers all decisions to AddEditPresenter
class AddEditActivity : AppCompatActivity() {

    private lateinit var presenter: AddEditPresenter

    // 1-to-1 fields with add_edit
    private lateinit var nameInput: EditText
    private lateinit var addressInput: EditText
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText
    private lateinit var imagePreview: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_edit)

        nameInput =
            findViewById(R.id.nameInput)

        addressInput =
            findViewById(R.id.addressInput)

        xInput =
            findViewById(R.id.xInput)

        yInput =
            findViewById(R.id.yInput)

        imagePreview = findViewById(R.id.imageView)

        // created after the fields are mapped, since it may call showBarista straight away when editing
        presenter = AddEditPresenter(this)

        findViewById<Button>(R.id.imageButton).setOnClickListener {
            presenter.doSelectImage()
        }

        findViewById<Button>(R.id.buttonLoc).setOnClickListener {
            presenter.doSetLocation()
        }

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            saveMark()
        }

        findViewById<Button>(R.id.cancelButton).setOnClickListener {
            presenter.doCancel()
        }

        val bottomNavigation =
            findViewById<BottomNavigationView>(
                R.id.bottom_navigation
            )

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.m_viewSaved -> {
                    presenter.doOpenList()
                    true
                }

                R.id.m_addNew -> {
                    presenter.doOpenAdd()
                    true
                }

                R.id.m_viewMap -> {
                    presenter.doOpenMap()
                    true
                }

                else -> false
            }
        }

        // editing parameters now handled by Presenter
    }

    // input checks stay in the view, presenter controls them
    private fun saveMark() {

        val name =
            nameInput.text.toString().trim()

        val address =
            addressInput.text.toString().trim()

        if (name.isEmpty()) {
            nameInput.error = "Title is required"
            return
        }

        val x =
            xInput.text.toString().toDoubleOrNull()

        if (x == null) {
            xInput.error = "Enter a valid number"
            return
        }

        val y =
            yInput.text.toString().toDoubleOrNull()

        if (y == null) {
            yInput.error = "Enter a valid number"
            return
        }

        presenter.doAddOrSave(name, address, x, y) // report back to presenter with data
    }

    // Presenter-called Methods \/\/\/
    // called if activity startes in edit mode
    fun showEditMode() {
        findViewById<TextView>(R.id.formTitle)
            .text = "Edit Mark"
    }

    // show a specific barista's data (loadExistingMark)
    fun showBarista(barista: BaristaModel) {
        nameInput.setText(barista.name)
        addressInput.setText(barista.address)
        xInput.setText(barista.x.toString())
        yInput.setText(barista.y.toString())

        val imageUri = barista.imageUri?.let { Uri.parse(it) }
        if (imageUri != null) {
            imagePreview.setImageURI(imageUri)
        } else {
            imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    // updates variables after their sub-activities are finished
    fun updateImage(uri: Uri) {
        imagePreview.setImageURI(uri)
    }
    fun showLocation(latitude: Double, longitude: Double) {
        xInput.setText(latitude.toString())
        yInput.setText(longitude.toString())
    }

    // message
    fun showMessage(message: String, long: Boolean = false) {
        Toast.makeText(
            this,
            message,
            if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
        ).show()
    }
}
