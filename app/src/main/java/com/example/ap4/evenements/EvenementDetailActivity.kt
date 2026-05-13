package com.example.ap4.evenements

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.ap4.R
import com.example.ap4.api.RetrofitClient
import com.example.ap4.models.Evenement
import com.example.ap4.models.IdPersonneRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EvenementDetailActivity : AppCompatActivity() {
    private var evenementId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_evenement_detail)

        // Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbarDetail)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        evenementId = intent.getIntExtra("EVENEMENT_ID", -1)

        if (evenementId != -1) {
            fetchEvenementDetail(evenementId)
        } else {
            Toast.makeText(this, "Évènement introuvable", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun fetchEvenementDetail(id: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getEvenementById(id)
                withContext(Dispatchers.Main) {
                    if (response.success && response.evenement != null) {
                        displayEvenement(response.evenement)
                    } else {
                        Toast.makeText(this@EvenementDetailActivity, response.message ?: "Erreur", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@EvenementDetailActivity, "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun displayEvenement(evenement: Evenement) {
        findViewById<TextView>(R.id.txtDetailTitre).text = evenement.titre
        findViewById<TextView>(R.id.txtDetailType).text = "Type : ${evenement.typeEvenement}"
        findViewById<TextView>(R.id.txtDetailLieu).text = "Lieu : ${evenement.lieu}"
        findViewById<TextView>(R.id.txtDetailAdresse).text = "Adresse : ${evenement.adresseLieu ?: "Non renseignée"}"
        findViewById<TextView>(R.id.txtDetailDate).text = "Date : ${evenement.date}"
        
        // Nettoyage des horaires
        val debut = evenement.heureDebut?.take(5) ?: "--:--"
        val fin = evenement.heureFin?.take(5) ?: "--:--"
        findViewById<TextView>(R.id.txtDetailHoraires).text = "Horaires : $debut - $fin"
        
        findViewById<TextView>(R.id.txtDetailPlaces).text = "Places : ${evenement.nbPlaces ?: 0}"
        findViewById<TextView>(R.id.txtDetailDescriptionEvt).text = evenement.description ?: "Aucune description."

        val btnInscrire = findViewById<Button>(R.id.btnInscrire)
        val txtLoginPrompt = findViewById<TextView>(R.id.txtLoginPrompt)
        
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)
        val userRole = sharedPref.getString("user_role", null)

        if (userId != -1) {
            // Utilisateur connecté
            txtLoginPrompt.visibility = View.GONE
            
            if (userRole == "adherent") {
                btnInscrire.visibility = View.VISIBLE
                btnInscrire.setOnClickListener {
                    performInscription(evenement.id, userId)
                }
            } else {
                // Coach ou Admin : on affiche un message informatif
                btnInscrire.visibility = View.GONE
                txtLoginPrompt.visibility = View.VISIBLE
                txtLoginPrompt.text = "Espace réservé aux inscriptions adhérents."
            }
        } else {
            // Non connecté
            btnInscrire.visibility = View.GONE
            txtLoginPrompt.visibility = View.VISIBLE
        }
    }

    private fun performInscription(idEvenement: Int, idPersonne: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.inscrireEvenement(idEvenement, IdPersonneRequest(idPersonne))
                withContext(Dispatchers.Main) {
                    if (response.success) {
                        Toast.makeText(this@EvenementDetailActivity, "Inscription réussie !", Toast.LENGTH_SHORT).show()
                        findViewById<Button>(R.id.btnInscrire).isEnabled = false
                        findViewById<Button>(R.id.btnInscrire).text = "Déjà inscrit"
                    } else {
                        Toast.makeText(this@EvenementDetailActivity, response.message ?: "Erreur", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@EvenementDetailActivity, "Erreur lors de l'inscription : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
