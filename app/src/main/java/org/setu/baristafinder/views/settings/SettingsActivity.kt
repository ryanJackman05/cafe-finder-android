package org.setu.baristafinder.views.settings

import org.setu.baristafinder.R
import org.setu.baristafinder.helpers.ConfirmDialog

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButtonToggleGroup

// View for the settings screen: theme toggle and clear-all button, deferring all decisions to SettingsPresenter
class SettingsActivity : AppCompatActivity() {

    private lateinit var presenter: SettingsPresenter
    private lateinit var themeToggle: MaterialButtonToggleGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settingsRoot)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        } // keep content clear of the status and navigation bars (as in MainActivity)

        themeToggle = findViewById(R.id.themeToggle)

        // created before the toggle listener, so showing the saved mode doesn't trigger a change
        presenter = SettingsPresenter(this)

        findViewById<MaterialToolbar>(R.id.settingsTopBar).setNavigationOnClickListener {
            presenter.doBack()
        }

        themeToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            presenter.doSetThemeMode(
                when (checkedId) {
                    R.id.themeLight -> AppCompatDelegate.MODE_NIGHT_NO
                    R.id.themeDark -> AppCompatDelegate.MODE_NIGHT_YES
                    else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                }
            )
        }

        findViewById<Button>(R.id.clearAllButton).setOnClickListener {
            ConfirmDialog(this).show(
                headerText = getString(R.string.clear_all_dialog_header),
                dialogText = getString(R.string.clear_all_dialog_text),
                confirmText = getString(R.string.clear_all_confirm),
                cancelText = getString(R.string.button_cancel),
                onConfirm = { presenter.doClearAll() }
            )
        }
    }

    // methods the presenter calls to update the screen

    fun showThemeMode(mode: Int) {
        themeToggle.check(
            when (mode) {
                AppCompatDelegate.MODE_NIGHT_NO -> R.id.themeLight
                AppCompatDelegate.MODE_NIGHT_YES -> R.id.themeDark
                else -> R.id.themeSystem
            }
        )
    }

    fun showCleared() {
        Toast.makeText(this, R.string.clear_all_done, Toast.LENGTH_SHORT).show()
    }
}
