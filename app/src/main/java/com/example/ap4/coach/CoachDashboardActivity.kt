package com.example.ap4.coach

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.ap4.MainActivity
import com.example.ap4.R
import com.example.ap4.adherent.AdherentDashboardActivity
import com.example.ap4.admin.AdminDashboardActivity
import com.example.ap4.api.RetrofitClient
import com.example.ap4.auth.LoginActivity
import com.example.ap4.boutique.BoutiqueActivity
import com.example.ap4.evenements.EvenementsActivity
import com.example.ap4.profil.ProfilActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class CoachDashboardActivity : AppCompatActivity() {
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_coach_dashboard)

        // Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbarCoach)
        setSupportActionBar(toolbar)

        // Bottom Navigation
        bottomNav = findViewById(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_profile
        
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val userRole = sharedPref.getString("user_role", null)
        
        // Afficher l'onglet Admin si le rôle est admin
        bottomNav.menu.findItem(R.id.nav_admin).isVisible = (userRole == "admin")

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
                R.id.nav_admin -> {
                    startActivity(Intent(this, AdminDashboardActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfilActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCoachManageEvents).setOnClickListener {
            // Redirection vers la gestion des événements coach
            // startActivity(Intent(this, CoachEvenementsActivity::class.java))
            Toast.makeText(this, "Gestion des événements coach", Toast.LENGTH_SHORT).show()
        }
    }
}
