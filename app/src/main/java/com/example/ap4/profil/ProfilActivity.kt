package com.example.ap4.profil

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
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
import com.example.ap4.coach.CoachDashboardActivity
import com.example.ap4.evenements.EvenementsActivity
import com.example.ap4.models.ProfileUpdateRequest
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfilActivity : AppCompatActivity() {
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil)

        // Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbarProfil)
        setSupportActionBar(toolbar)

        val edtNom = findViewById<EditText>(R.id.edtProfilNom)
        val edtPrenom = findViewById<EditText>(R.id.edtProfilPrenom)
        val edtEmail = findViewById<EditText>(R.id.edtProfilEmail)
        val edtPassword = findViewById<EditText>(R.id.edtProfilPassword)
        val btnUpdate = findViewById<Button>(R.id.btnUpdateProfil)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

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
                R.id.nav_profile -> true
                else -> false
            }
        }

        // Charger les données actuelles
        edtNom.setText(sharedPref.getString("user_nom", ""))
        edtPrenom.setText(sharedPref.getString("user_prenom", ""))
        edtEmail.setText(sharedPref.getString("user_email", ""))

        btnUpdate.setOnClickListener {
            val nom = edtNom.text.toString()
            val prenom = edtPrenom.text.toString()
            val email = edtEmail.text.toString()
            val password = edtPassword.text.toString().takeIf { it.isNotEmpty() }

            updateProfile(ProfileUpdateRequest(nom, prenom, email, password))
        }

        btnLogout.setOnClickListener {
            sharedPref.edit().clear().apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun updateProfile(request: ProfileUpdateRequest) {
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) {
            Toast.makeText(this, "Erreur : Utilisateur non connecté", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.updateProfil(userId, request)
                withContext(Dispatchers.Main) {
                    if (response.success) {
                        with(sharedPref.edit()) {
                            putString("user_nom", request.nom)
                            putString("user_prenom", request.prenom)
                            putString("user_email", request.email)
                            apply()
                        }
                        Toast.makeText(this@ProfilActivity, "Profil mis à jour !", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@ProfilActivity, response.message ?: "Erreur", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ProfilActivity, "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
