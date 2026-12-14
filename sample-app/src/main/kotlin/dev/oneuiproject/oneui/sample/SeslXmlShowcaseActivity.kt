package dev.oneuiproject.oneui.sample

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SearchView
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.oneui.floatingactioncontainer.FloatingBottomLayout
import dev.oneuiproject.oneui.design.R as DesignR
import dev.oneuiproject.oneui.layout.NavDrawerLayout
import dev.oneuiproject.oneui.layout.ToolbarLayout
import dev.oneuiproject.oneui.layout.compat.Sesl9ToolbarCompatibility
import dev.oneuiproject.oneui.navigation.widget.DrawerNavigationView
import dev.oneuiproject.oneui.sample.fragments.ListsFragment
import dev.oneuiproject.oneui.sample.fragments.NavigationFragment
import dev.oneuiproject.oneui.sample.fragments.PickersFragment
import dev.oneuiproject.oneui.sample.fragments.ProgressSeekBarFragment
import dev.oneuiproject.oneui.sample.fragments.WidgetsFragment
import dev.oneuiproject.oneui.widget.SemToast

class SeslXmlShowcaseActivity : AppCompatActivity() {

    lateinit var drawerLayout: NavDrawerLayout
        private set

    private var floatingBottomBar: FloatingBottomLayout? = null
    private var bottomNav: BottomNavigationView? = null
    private var syncingBottomNav = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sesl_xml_showcase)

        drawerLayout = findViewById(R.id.drawer_layout)
        val root = findViewById<ViewGroup>(android.R.id.content)
        Sesl9ToolbarCompatibility.install(root)

        val coordinator = findViewById<CoordinatorLayout>(DesignR.id.toolbarlayout_coordinator_layout)
        val inflatedNav = LayoutInflater.from(this)
            .inflate(R.layout.view_floating_blur_bottom_nav, coordinator, false) as BottomNavigationView
        Sesl9ToolbarCompatibility.applyFloatingBottomNavStyle(inflatedNav, this)
        bottomNav = inflatedNav
        floatingBottomBar = Sesl9ToolbarCompatibility.installFloatingBottomBar(
            coordinator = coordinator,
            bottomBar = inflatedNav,
            applyNavigationBarInsets = true,
        )

        inflatedNav.setOnItemSelectedListener { item ->
            if (syncingBottomNav) return@setOnItemSelectedListener true
            when (item.itemId) {
                R.id.bn_widgets -> showFragment(WidgetsFragment(), "Widgets & Cards", R.id.bn_widgets)
                R.id.bn_pickers -> showFragment(PickersFragment(), "Pickers & Dialogs", R.id.bn_pickers)
                R.id.bn_lists -> showFragment(ListsFragment(), "Lists & IndexScroll", R.id.bn_lists)
                R.id.bn_navigation -> showFragment(NavigationFragment(), "Tabs & BottomSheet", R.id.bn_navigation)
                else -> false
            }
        }

        addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_main_toolbar, menu)
            }

            override fun onMenuItemSelected(item: MenuItem): Boolean = when (item.itemId) {
                R.id.menu_search -> {
                    startSearch()
                    true
                }
                R.id.menu_action_mode -> {
                    startListActionMode()
                    true
                }
                R.id.menu_toggle_theme -> {
                    val next = if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES) {
                        AppCompatDelegate.MODE_NIGHT_NO
                    } else {
                        AppCompatDelegate.MODE_NIGHT_YES
                    }
                    AppCompatDelegate.setDefaultNightMode(next)
                    true
                }
                R.id.menu_preferences -> {
                    startActivity(Intent(this@SeslXmlShowcaseActivity, PreferenceActivity::class.java))
                    true
                }
                R.id.menu_about -> {
                    startActivity(Intent(this@SeslXmlShowcaseActivity, SampleAboutActivity::class.java))
                    true
                }
                R.id.menu_compose -> {
                    startActivity(Intent(this@SeslXmlShowcaseActivity, MainActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        })

        findViewById<DrawerNavigationView>(R.id.navigation_view).setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_widgets -> showFragment(WidgetsFragment(), "Widgets & Cards", R.id.bn_widgets)
                R.id.nav_progress_seekbar -> showFragment(ProgressSeekBarFragment(), "Progress & SeekBars", null)
                R.id.nav_pickers -> showFragment(PickersFragment(), "Pickers & Dialogs", R.id.bn_pickers)
                R.id.nav_navigation -> showFragment(NavigationFragment(), "Tabs & BottomSheet", R.id.bn_navigation)
                R.id.nav_lists -> showFragment(ListsFragment(), "Lists & IndexScroll", R.id.bn_lists)
                R.id.nav_preferences -> {
                    startActivity(Intent(this, PreferenceActivity::class.java))
                    drawerLayout.setDrawerOpen(false, animate = true)
                    false
                }
                R.id.nav_about -> {
                    startActivity(Intent(this, SampleAboutActivity::class.java))
                    drawerLayout.setDrawerOpen(false, animate = true)
                    false
                }
                R.id.nav_compose -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    false
                }
                else -> false
            }
        }

        if (savedInstanceState == null) {
            showFragment(WidgetsFragment(), "Widgets & Cards", R.id.bn_widgets)
        }
    }

    private fun startSearch() {
        val current = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
        if (current !is ListsFragment) {
            showFragment(ListsFragment(), "Lists & IndexScroll", R.id.bn_lists)
        }
        drawerLayout.startSearchMode(
            object : ToolbarLayout.SearchModeListener {
                override fun onSearchModeToggle(searchView: SearchView, isActive: Boolean) {
                    floatingBottomBar?.isVisible = !isActive
                    if (!isActive) {
                        (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? ListsFragment)?.filter("")
                    }
                }

                override fun onQueryTextSubmit(query: String?): Boolean {
                    (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? ListsFragment)
                        ?.filter(query.orEmpty())
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? ListsFragment)
                        ?.filter(newText.orEmpty())
                    return true
                }
            }
        )
    }

    private fun startListActionMode() {
        val current = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
        val listsFragment = if (current is ListsFragment) {
            current
        } else {
            ListsFragment().also { showFragment(it, "Lists & IndexScroll", R.id.bn_lists) }
        }
        supportFragmentManager.executePendingTransactions()
        listsFragment.onSelectionChanged = { count, allChecked ->
            drawerLayout.updateAllSelector(count, true, allChecked)
        }
        floatingBottomBar?.isVisible = false
        listsFragment.setActionMode(true)
        drawerLayout.startActionMode(
            object : ToolbarLayout.ActionModeListener {
                override fun onInflateActionMenu(menu: Menu, menuInflater: MenuInflater) {
                    menu.add(0, 1, 0, "Done")
                }

                override fun onEndActionMode() {
                    floatingBottomBar?.isVisible = true
                    listsFragment.setActionMode(false)
                }

                override fun onMenuItemClicked(item: MenuItem): Boolean {
                    SemToast.makeText(this@SeslXmlShowcaseActivity, "ActionMode complete", SemToast.LENGTH_SHORT).show()
                    drawerLayout.endActionMode()
                    return true
                }

                override fun onSelectAll(isChecked: Boolean) {
                    listsFragment.selectAll(isChecked)
                }
            }
        )
    }

    private fun showFragment(fragment: Fragment, title: String, bottomNavId: Int?): Boolean {
        drawerLayout.setTitle(title)
        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
        drawerLayout.setDrawerOpen(false, animate = true)
        if (bottomNavId != null) {
            syncingBottomNav = true
            bottomNav?.selectedItemId = bottomNavId
            syncingBottomNav = false
        }
        return true
    }
}
