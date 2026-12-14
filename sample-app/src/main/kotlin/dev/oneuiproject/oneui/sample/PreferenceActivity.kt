package dev.oneuiproject.oneui.sample

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.MenuProvider
import androidx.preference.Preference
import androidx.preference.SeekBarPreference
import androidx.preference.SwitchPreferenceCompat
import dev.oneuiproject.oneui.ktx.addRelativeLinksCard
import dev.oneuiproject.oneui.ktx.onClick
import dev.oneuiproject.oneui.layout.ToolbarLayout
import dev.oneuiproject.oneui.layout.compat.Sesl9ToolbarCompatibility
import dev.oneuiproject.oneui.preference.InsetPreferenceCategory
import dev.oneuiproject.oneui.preference.SuggestionCardPreference
import dev.oneuiproject.oneui.preference.TipsCardPreference
import dev.oneuiproject.oneui.preference.app.InsetPreferenceFragment
import dev.oneuiproject.oneui.widget.RelativeLink
import dev.oneuiproject.oneui.widget.SemToast

class PreferenceActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_preferences)

        findViewById<ToolbarLayout>(R.id.toolbar_layout).apply {
            setNavigationButtonOnClickListener { finish() }
        }
        addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_preferences, menu)
            }

            override fun onMenuItemSelected(item: MenuItem): Boolean = when (item.itemId) {
                R.id.pref_menu_toggle_theme -> {
                    val next = if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES) {
                        AppCompatDelegate.MODE_NIGHT_NO
                    } else {
                        AppCompatDelegate.MODE_NIGHT_YES
                    }
                    AppCompatDelegate.setDefaultNightMode(next)
                    true
                }
                R.id.pref_menu_about -> {
                    startActivity(Intent(this@PreferenceActivity, SampleAboutActivity::class.java))
                    true
                }
                else -> false
            }
        })
        Sesl9ToolbarCompatibility.install(findViewById<ViewGroup>(android.R.id.content))

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.preferences_container, SamplePreferencesFragment())
                .commitNow()
        }
    }

    class SamplePreferencesFragment : InsetPreferenceFragment() {
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.preferences, rootKey)

            findPreference<TipsCardPreference>("pref_tips")?.apply {
                addButton("Test Action") {
                    SemToast.makeText(requireContext(), "TipsCardPreference action clicked", SemToast.LENGTH_SHORT).show()
                }
            }

            findPreference<SuggestionCardPreference>("pref_suggestion")?.apply {
                val inset = findPreference<InsetPreferenceCategory>("pref_suggestion_inset")
                setOnClosedClickedListener {
                    preferenceScreen.removePreference(this)
                    inset?.let { preferenceScreen.removePreference(it) }
                }
                setActionButtonOnClickListener {
                    startTurnOnAnimation("Applied")
                }
            }

            findPreference<Preference>("pref_about_link")?.onClick {
                startActivity(Intent(requireContext(), SampleAboutActivity::class.java))
            }

            findPreference<SwitchPreferenceCompat>("pref_switch")?.setOnPreferenceChangeListener { _, newValue ->
                SemToast.makeText(requireContext(), "Frosted chrome: $newValue", SemToast.LENGTH_SHORT).show()
                true
            }

            findPreference<SeekBarPreference>("pref_seekbar")?.setOnPreferenceChangeListener { _, newValue ->
                SemToast.makeText(requireContext(), "Corner radius: $newValue", SemToast.LENGTH_SHORT).show()
                true
            }
        }

        override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)
            addRelativeLinksCard(
                RelativeLink("Widgets Showcase") {
                    requireActivity().finish()
                },
                RelativeLink("About One UI 9.5") {
                    startActivity(Intent(requireContext(), SampleAboutActivity::class.java))
                },
            )
            preferenceScreen?.addBottomInset()
        }
    }
}
