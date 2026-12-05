package org.setu.baristafinder

import org.setu.baristafinder.views.barista.AddEditActivity
import org.setu.baristafinder.views.baristalist.ListActivity
import org.setu.baristafinder.views.home.MainActivity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.setu.baristafinder.models.BaristaModel

class MapViewActivity : AppCompatActivity() {
    // will contain code for map view when implemented. For now will remain an empty view with a return button.

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_map)

        val returnButton =
            findViewById<Button>(R.id.returnButton)
        returnButton.setOnClickListener {

            startActivity(
                Intent(this, MainActivity::class.java)
            )
        }

        val bottomNavigation =
            findViewById<BottomNavigationView>(
                R.id.bottom_navigation
            )

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.m_viewSaved -> {
                    startActivity(
                        Intent(this, ListActivity::class.java)
                    )
                    true
                }

                R.id.m_addNew -> {
                    startActivity(
                        Intent(this, AddEditActivity::class.java)
                    )
                    true
                }

                R.id.m_viewMap -> {
                    startActivity(
                        Intent(this, MainActivity::class.java)
                    )
                    true
                }

                else -> false
            }
        }
    }
}