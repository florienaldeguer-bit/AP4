package com.example.ap4.adherent

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.MainActivity
import com.example.ap4.R
import com.example.ap4.api.RetrofitClient
import com.example.ap4.boutique.BoutiqueActivity
import com.example.ap4.evenements.EvenementHomeAdapter
import com.example.ap4.evenements.EvenementsActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdherentDashboardActivity : AppCompatActivity() {
    private lateinit var rvEvenements: RecyclerView
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_adherent_dashboard)

        // Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbarAdherent)
        setSupportActionBar(toolbar)

        rvEvenements = findViewById(R.id.rvAdherentEvenements)
        rvEvenements.layoutManager = LinearLayoutManager(this)

        // Bottom Navigation
        bottomNav = findViewById(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_profile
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
                R.id.nav_profile -> true
                else -> false
            }
        }

        findViewById<Button>(R.id.btnDeconnexion).setOnClickListener {
            logout()
        }

        fetchEvenements()
    }

    private fun logout() {
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        sharedPref.edit().clear().apply()
        Toast.makeText(this, "Déconnecté", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun fetchEvenements() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getEvenements()
                withContext(Dispatchers.Main) {
                    if (response.success && response.evenements != null) {
                        // Utilisation de EvenementHomeAdapter pour le RecyclerView
                        rvEvenements.adapter = EvenementHomeAdapter(response.evenements)
                    } else {
                        Toast.makeText(this@AdherentDashboardActivity, response.message ?: "Erreur", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AdherentDashboardActivity, "Erreur : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
