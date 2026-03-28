package com.example.emergencyqr

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)

    val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)


    if (savedInstanceState == null) {
        loadFragment(MedicalFragment())
    }

    bottomNav.setOnItemSelectedListener {
        when (it.itemId) {

            R.id.nav_medical -> {
                loadFragment(MedicalFragment())
                true
            }

            R.id.nav_search -> {
                loadFragment(SearchFragment())
                true
            }

            R.id.nav_scanner -> {
                loadFragment(ScannerFragment())
                true
            }

            else -> false
        }
    }
}

private fun loadFragment(fragment: Fragment) {
    supportFragmentManager.beginTransaction()
        .replace(R.id.fragmentContainer, fragment)
        .commit()
}
}