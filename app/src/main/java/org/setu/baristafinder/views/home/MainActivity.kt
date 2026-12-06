package org.setu.baristafinder.views.home

import org.setu.baristafinder.R

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView

// View for the home screen: sets up the buttons and defers all decisions to MainPresenter
class MainActivity : AppCompatActivity() {

    private lateinit var presenter: MainPresenter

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

        val viewMarksButton =
            findViewById<Button>(R.id.savedListButton)

        val addMarkButton =
            findViewById<Button>(R.id.addButton)

        viewMarksButton.setOnClickListener {
            presenter.doOpenList()
        }

        addMarkButton.setOnClickListener {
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
}