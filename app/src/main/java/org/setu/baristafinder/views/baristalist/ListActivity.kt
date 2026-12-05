package org.setu.baristafinder.views.baristalist

import org.setu.baristafinder.helpers.ConfirmDialog
import org.setu.baristafinder.R

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

import org.setu.baristafinder.models.BaristaModel

// View for the saved list screen: sets up the list and controls, and defers all decisions to ListPresenter
class ListActivity : AppCompatActivity() {

    private lateinit var presenter: ListPresenter

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: SavedBaristaAdapter // TODO add

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list)

        presenter = ListPresenter(this)

        recyclerView =
            findViewById(R.id.marksRecyclerView)

        adapter = SavedBaristaAdapter( // Adapter handles data -> view/partial mapping, AppData handles storage
            baristaModels = emptyList(), // filled by the presenter in onResume

            listener = object : BaristaItemListener { // create anonymous/blank object that implements (:) BaristaItemListener
                // within the object declaration, these functions must be implemented
                override fun onItemClick(barista: BaristaModel) {
                    presenter.doEditBarista(barista)
                }

                override fun onItemLongClick(barista: BaristaModel): Boolean {
                    ConfirmDialog(this@ListActivity).show( // construct Dialog handler, and run .show
                        headerText = "Delete Saved Barista",
                        dialogText = "Delete Barista ${barista.name}?",
                        onConfirm = { presenter.doDeleteBarista(barista) }
                    )
                    return true // confirm dialog created, TODO OPT check if this is practical or needed
                }
            }
        )

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter = adapter

        val nameSearch =
            findViewById<EditText>(R.id.nameSearchInput)
        nameSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                presenter.doSearch(s?.toString() ?: "") // all data logic now handled by presenter
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) { }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { }
        })

        val returnButton =
            findViewById<Button>(R.id.returnButton)
        returnButton.setOnClickListener {
            presenter.doOpenHome()
        }

        // new button for quickly making data
        val createButton =
            findViewById<Button>(R.id.createButton)
        createButton.setOnClickListener {
            presenter.doCreateSampleData()
        }

        val bottomNavigation =
            findViewById<BottomNavigationView>(
                R.id.bottom_navigation
            )

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.m_viewSaved -> {
                    presenter.doOpenHome()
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
    }

    override fun onResume() {
        super.onResume()
        // runs straight after onCreate too, and reloads after returning from add/edit
        presenter.loadBaristas() // update list
    }

    // method the presenter calls to update the screen
    fun showBaristas(baristas: List<BaristaModel>) {
        adapter.updateMarks(baristas)
    }
}

interface BaristaItemListener { // interface of methods for activity to derive from for each item

    fun onItemClick(barista: BaristaModel)

    fun onItemLongClick(barista: BaristaModel): Boolean

}