package com.example.ap4.admin

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.ap4.MainActivity
import com.example.ap4.R
import com.example.ap4.boutique.BoutiqueActivity
import com.example.ap4.evenements.EvenementsActivity
import com.example.ap4.profil.ProfilActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        // Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbarAdmin)
        setSupportActionBar(toolbar)

        // Bottom Navigation
        bottomNav = findViewById(R.id.bottom_navigation)
        
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val userRole = sharedPref.getString("user_role", null)
        
        // S'assurer que l'item Admin est visible pour l'admin
        bottomNav.menu.findItem(R.id.nav_admin)?.isVisible = (userRole == "admin")
        bottomNav.selectedItemId = R.id.nav_admin

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_events -> {
                    startActivity(Intent(this, EvenementsActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_shop -> {
                    startActivity(Intent(this, BoutiqueActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_admin -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfilActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        // Configuration des boutons du dashboard
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnManageEvents).setOnClickListener {
            startActivity(Intent(this, AdminManageEventsActivity::class.java))
        }
        
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnManageShop).setOnClickListener {
            startActivity(Intent(this, AdminManageProductsActivity::class.java))
        }
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnManageOrders).setOnClickListener {
            startActivity(Intent(this, AdminManageOrdersActivity::class.java))
        }
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnManageUsers).setOnClickListener {
            Toast.makeText(this, "Gestion des utilisateurs à venir", Toast.LENGTH_SHORT).show()
        }
    }
}
