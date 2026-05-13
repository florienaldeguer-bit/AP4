package com.example.ap4.evenements

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.MainActivity
import com.example.ap4.R
import com.example.ap4.adherent.AdherentDashboardActivity
import com.example.ap4.api.RetrofitClient
import com.example.ap4.auth.LoginActivity
import com.example.ap4.boutique.BoutiqueActivity
import com.example.ap4.coach.CoachDashboardActivity
import com.example.ap4.profil.ProfilActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EvenementsActivity : AppCompatActivity() {
    private lateinit var rvEvenements: RecyclerView
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_evenements)

        // Config de la Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbarEvenements)
        setSupportActionBar(toolbar)
        // On enlève la flèche de retour
        supportActionBar?.setDisplayHomeAsUpEnabled(false)

        rvEvenements = findViewById(R.id.rvEvenements)
        rvEvenements.layoutManager = LinearLayoutManager(this)

        // Bottom Navigation
        bottomNav = findViewById(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_events
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_events -> true
                R.id.nav_shop -> {
                    startActivity(Intent(this, BoutiqueActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    navigateToProfile()
                    true
                }
                else -> false
            }
        }

        fetchEvenements()
    }

    private fun navigateToProfile() {
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPref.getString("user_email", null) != null
        if (isLoggedIn) {
            val role = sharedPref.getString("user_role", null)
            when (role) {
                "adherent" -> startActivity(Intent(this, AdherentDashboardActivity::class.java))
                "coach" -> startActivity(Intent(this, CoachDashboardActivity::class.java))
                else -> startActivity(Intent(this, ProfilActivity::class.java))
            }
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }

    private fun fetchEvenements() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getEvenements()
                withContext(Dispatchers.Main) {
                    if (response.success && response.evenements != null) {
                        if (response.evenements.isEmpty()) {
                            Toast.makeText(this@EvenementsActivity, "Aucun évènement disponible", Toast.LENGTH_SHORT).show()
                        } else {
                            rvEvenements.adapter = EvenementHomeAdapter(response.evenements)
                        }
                    } else {
                        Toast.makeText(this@EvenementsActivity, response.message ?: "Erreur de chargement", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@EvenementsActivity, "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
