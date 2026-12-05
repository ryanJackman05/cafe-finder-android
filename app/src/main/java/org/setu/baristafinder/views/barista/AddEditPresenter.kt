package org.setu.baristafinder.views.barista

import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import android.app.Activity.RESULT_OK
import org.setu.baristafinder.main.AppData
import org.setu.baristafinder.models.BaristaModel
import org.setu.baristafinder.views.baristalist.ListActivity
import org.setu.baristafinder.views.editlocation.MapPickerActivity
import org.setu.baristafinder.views.home.MainActivity
import org.setu.baristafinder.views.map.MapListActivity

// Presenter for the add/edit screen: tracks edit mode, handles picker results and talks to the store.
// The view (AddEditActivity) forwards user actions here through the do...() methods.
class AddEditPresenter(private val view: AddEditActivity) { // initialised by AddEditActivity

    private val app: AppData = view.application as AppData
    private var barista = BaristaModel()
    private var edit = false

    // Launchers for each sub-activity
    private lateinit var imageIntentLauncher: ActivityResultLauncher<Array<String>>
    private lateinit var mapIntentLauncher: ActivityResultLauncher<Intent>

    init {
        // launchers must be registered while the view is being created
        registerImagePickerCallback()
        registerMapCallback()

        val id = view.intent.getLongExtra("id", -1L) // see ListActivity editBarista / MapListActivity edit button
        if (id != -1L) {
            val found = app.baristaStore.findOne(id)
            if (found == null) {
                view.showMessage("Mark not found")
                view.finish()
            } else {
                edit = true
                barista = found.copy() // work on a copy; the store is only changed on save
                view.showEditMode()
                view.showBarista(barista)
            }
        }
    }

    fun doAddOrSave(name: String, address: String, x: Double, y: Double) {
        barista.name = name
        barista.address = address
        barista.x = x
        barista.y = y

        if (!edit) {
            try { // to catch failed validate() calls from the barista store
                app.baristaStore.create(barista)
                view.showMessage("Mark created")
            } catch (e: IllegalArgumentException) {
                view.showMessage(e.message ?: "Please check the entered values.", long = true)
            }
        } else {
            app.baristaStore.update(barista)
            view.showMessage("Mark updated")
        }

        view.finish()
    }

    // close the view
    fun doCancel() {
        view.finish()
    }

    // activity launchers
    fun doSelectImage() {
        imageIntentLauncher.launch(arrayOf("image/*"))
    }

    fun doSetLocation() {
        val intent = Intent(view, MapPickerActivity::class.java)
        val b: BaristaModel? = if (edit) app.baristaStore.findOne(barista.id) else null
        if (b != null) {
            intent.putExtra("latitude", b.x)
            intent.putExtra("longitude", b.y)
        }
        mapIntentLauncher.launch(intent)
    }

    // bottom navigation launchers
    fun doOpenList() {
        view.startActivity(Intent(view, ListActivity::class.java))
    }

    fun doOpenAdd() {
        view.startActivity(Intent(view, MainActivity::class.java))
    }

    fun doOpenMap() {
        view.startActivity(Intent(view, MapListActivity::class.java))
    }

    // register callbacks for sub-activities
    private fun registerImagePickerCallback() {
        imageIntentLauncher =
            view.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                if (uri != null) {
                    // Keep access to the document URI for later use, when supported.
                    try {
                        view.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: SecurityException) {
                        // Some providers may not grant persistable access.
                    }

                    barista.imageUri = uri.toString()
                    view.updateImage(uri)
                }
            }
    }

    private fun registerMapCallback() {
        mapIntentLauncher =
            view.registerForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val data = result.data ?: return@registerForActivityResult
                    view.showLocation(
                        data.getDoubleExtra("latitude", 0.0),
                        data.getDoubleExtra("longitude", 0.0)
                    )
                }
            }
    }
}
