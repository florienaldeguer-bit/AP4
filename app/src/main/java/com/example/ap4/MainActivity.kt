package com.example.ap4

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.adherent.AdherentDashboardActivity
import com.example.ap4.admin.AdminDashboardActivity
import com.example.ap4.api.RetrofitClient
import com.example.ap4.auth.LoginActivity
import com.example.ap4.auth.RegisterActivity
import com.example.ap4.boutique.BoutiqueActivity
import com.example.ap4.boutique.ProduitHomeAdapter
import com.example.ap4.coach.CoachDashboardActivity
import com.example.ap4.evenements.EvenementHomeAdapter
import com.example.ap4.evenements.EvenementsActivity
import com.example.ap4.profil.ProfilActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var rvEvenements: RecyclerView
    private lateinit var rvProduits: RecyclerView
    private lateinit var btnActionRole: Button
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Configuration Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Initialisation des vues
        rvEvenements = findViewById(R.id.rvEvenementsHome)
        rvProduits = findViewById(R.id.rvProduitsHome)
        btnActionRole = findViewById(R.id.btnActionRole)
        bottomNav = findViewById(R.id.bottom_navigation)

        // Config des RecyclerView en horizontal
        rvEvenements.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvProduits.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        // Gestion du menu du bas
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_events -> {
                    startActivity(Intent(this, EvenementsActivity::class.java))
                    true
                }
                R.id.nav_shop -> {
                    startActivity(Intent(this, BoutiqueActivity::class.java))
                    true
                }
                R.id.nav_admin -> {
                    startActivity(Intent(this, AdminDashboardActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    navigateToProfile()
                    true
                }
                else -> false
            }
        }

        setupUI()
        loadHomeData()
    }

    private fun navigateToProfile() {
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPref.getString("user_email", null) != null
        if (isLoggedIn) {
            // Désormais, l'onglet Profil mène TOUJOURS à la page de profil (ProfilActivity)
            startActivity(Intent(this, ProfilActivity::class.java))
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun setupUI() {
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val userEmail = sharedPref.getString("user_email", null)
        val userRole = sharedPref.getString("user_role", null)

        // Afficher l'onglet Admin si le rôle est admin
        bottomNav.menu.findItem(R.id.nav_admin).isVisible = (userRole == "admin")

        if (userEmail != null) {
            btnActionRole.visibility = View.VISIBLE
            setupRoleButton(userRole)
        } else {
            btnActionRole.visibility = View.GONE
        }
        
        invalidateOptionsMenu()
    }

    private fun setupRoleButton(role: String?) {
        when (role) {
            "adherent" -> {
                btnActionRole.text = "Mon Espace Adhérent"
                btnActionRole.setOnClickListener { startActivity(Intent(this, AdherentDashboardActivity::class.java)) }
            }
            "coach" -> {
                btnActionRole.text = "Mon Espace Coach"
                btnActionRole.setOnClickListener { startActivity(Intent(this, CoachDashboardActivity::class.java)) }
            }
            "admin" -> {
                btnActionRole.text = "Tableau de bord Admin"
                btnActionRole.setOnClickListener { startActivity(Intent(this, AdminDashboardActivity::class.java)) }
            }
            else -> {
                btnActionRole.text = "Mon Profil"
                btnActionRole.setOnClickListener { startActivity(Intent(this, ProfilActivity::class.java)) }
            }
        }
    }

    private fun loadHomeData() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getHome()
                withContext(Dispatchers.Main) {
                    if (response.success) {
                        response.evenements?.let { rvEvenements.adapter = EvenementHomeAdapter(it) }
                        response.produits?.let { rvProduits.adapter = ProduitHomeAdapter(it) }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_general, menu)
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPref.getString("user_email", null) != null
        menu?.findItem(R.id.action_login)?.isVisible = !isLoggedIn
        menu?.findItem(R.id.action_register)?.isVisible = !isLoggedIn
        menu?.findItem(R.id.action_logout)?.isVisible = isLoggedIn
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_login -> {
                startActivity(Intent(this, LoginActivity::class.java))
                return true
            }
            R.id.action_register -> {
                startActivity(Intent(this, RegisterActivity::class.java))
                return true
            }
            R.id.action_logout -> {
                logoutUser()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun logoutUser() {
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        sharedPref.edit().clear().apply()
        Toast.makeText(this, "Déconnecté", Toast.LENGTH_SHORT).show()
        setupUI()
    }
}
