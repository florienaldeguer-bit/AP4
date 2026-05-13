package com.example.ap4.boutique

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.MainActivity
import com.example.ap4.R
import com.example.ap4.adherent.AdherentDashboardActivity
import com.example.ap4.api.RetrofitClient
import com.example.ap4.auth.LoginActivity
import com.example.ap4.coach.CoachDashboardActivity
import com.example.ap4.evenements.EvenementsActivity
import com.example.ap4.profil.ProfilActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BoutiqueActivity : AppCompatActivity() {
    private lateinit var rvBoutique: RecyclerView
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_boutique)

        // Configuration Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbarBoutique)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)

        rvBoutique = findViewById(R.id.rvBoutique)
        rvBoutique.layoutManager = GridLayoutManager(this, 2)

        // Bouton Panier (optionnel si vous avez l'icône en haut)
        findViewById<FloatingActionButton>(R.id.fabCart).setOnClickListener {
            startActivity(Intent(this, PanierActivity::class.java))
        }

        bottomNav = findViewById(R.id.bottom_navigation)
        bottomNav.selectedItemId = R.id.nav_shop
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
                R.id.nav_shop -> true
                R.id.nav_profile -> {
                    navigateToProfile()
                    true
                }
                else -> false
            }
        }

        fetchProduits()
    }

    // Afficher l'icône du panier dans la barre du haut
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_boutique, menu)
        return true
    }

    // Gérer le clic sur l'icône du panier
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_panier -> {
                startActivity(Intent(this, PanierActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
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

    private fun fetchProduits() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getProduits()
                withContext(Dispatchers.Main) {
                    if (response.success && response.produits != null) {
                        if (response.produits.isEmpty()) {
                            Toast.makeText(this@BoutiqueActivity, "Aucun produit disponible", Toast.LENGTH_SHORT).show()
                        } else {
                            rvBoutique.adapter = ProduitBoutiqueAdapter(response.produits)
                        }
                    } else {
                        Toast.makeText(this@BoutiqueActivity, response.message ?: "Erreur de chargement", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BoutiqueActivity, "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
