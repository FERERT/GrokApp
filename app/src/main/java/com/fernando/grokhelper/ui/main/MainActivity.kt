package com.fernando.grokhelper.ui.main

import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.drawerlayout.widget.DrawerLayout
import com.fernando.grokhelper.R
import com.google.android.material.navigation.NavigationView
import androidx.navigation.fragment.NavHostFragment   // <- important import
import androidx.navigation.ui.setupWithNavController // (optional but nice)

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var toolbar: Toolbar
    private lateinit var toggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        //Find views
        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)
        toolbar = findViewById(R.id.toolbar)

        //Use Toolbar as ActionBar
        setSupportActionBar(toolbar)

        // 1) Get the NavHostFragment from the layout
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        // 2) Get its NavController
        val navController = navHostFragment.navController

        // 3) Hook the NavigationView to the NavController
        navigationView.setupWithNavController(navController)

        // 5) Drawer toggle (hamburger icon opens/closes drawer)
        toggle = ActionBarDrawerToggle(
            this,
            drawerLayout,
            toolbar,
            R.string.nav_open,
            R.string.nav_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        toggle.drawerArrowDrawable.color =
            ContextCompat.getColor(this, android.R.color.white)
    }
    override fun onSupportNavigateUp(): Boolean {
        // Later add Up navigation (back arrow), this will delegate to NavController
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        return navHostFragment.navController.navigateUp() || super.onSupportNavigateUp()
    }
}
