package org.setu.baristafinder.views.home

import org.setu.baristafinder.R

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.setu.baristafinder.models.BaristaModel

// View for the home screen: shows a suggested barista and the Add button, deferring all decisions to MainPresenter
class MainActivity : AppCompatActivity() {

    private lateinit var presenter: MainPresenter

    private lateinit var suggestionLabel: TextView
    private lateinit var suggestionImage: ImageView
    private lateinit var suggestionName: TextView
    private lateinit var suggestionAddress: TextView
    private lateinit var suggestionDistance: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        } // applies insets to the main view by the system's bottom and top navigation

        presenter = MainPresenter(this)

        // settings icon on the left of the top bar
        findViewById<MaterialToolbar>(R.id.topBar).setNavigationOnClickListener {
            presenter.doOpenSettings()
        }

        suggestionLabel = findViewById(R.id.suggestionLabel)
        suggestionImage = findViewById(R.id.suggestionImage)
        suggestionName = findViewById(R.id.suggestionName)
        suggestionAddress = findViewById(R.id.suggestionAddress)
        suggestionDistance = findViewById(R.id.suggestionDistance)

        // same action as the nav bar's Add button
        findViewById<Button>(R.id.homeAddButton).setOnClickListener {
            presenter.doOpenAdd()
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
    }

    override fun onResume() {
        super.onResume()
        presenter.loadSuggestion()
    }

    // methods the presenter calls to update the screen

    fun showSuggestion(barista: BaristaModel) {
        suggestionLabel.text = getString(R.string.home_suggestion_label)
        suggestionName.text = barista.name
        suggestionAddress.text = barista.address
        suggestionImage.visibility = View.VISIBLE

        if (barista.imageUri != null) {
            suggestionImage.setImageURI(Uri.parse(barista.imageUri))
        } else {
            suggestionImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    fun showDistance(metres: Int) {
        suggestionDistance.text = getString(R.string.home_distance, metres)
    }

    fun clearDistance() {
        suggestionDistance.text = ""
    }

    fun showNoBaristas() {
        suggestionLabel.text = getString(R.string.home_empty_label)
        suggestionName.text = getString(R.string.home_empty_title)
        suggestionAddress.text = getString(R.string.home_empty_text)
        suggestionImage.visibility = View.GONE
    }
}