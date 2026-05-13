package com.example.ap4.boutique

import android.content.Context
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.R
import com.example.ap4.api.RetrofitClient
import com.example.ap4.models.CommandeRequest
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class PanierActivity : AppCompatActivity() {

    private lateinit var rvPanier: RecyclerView
    private lateinit var adapter: PanierAdapter
    private lateinit var txtTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_panier)

        val toolbar = findViewById<Toolbar>(R.id.toolbarPanier)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        rvPanier = findViewById(R.id.rvPanier)
        rvPanier.layoutManager = LinearLayoutManager(this)
        txtTotal = findViewById(R.id.txtTotalPanier)

        adapter = PanierAdapter(CartManager.getItems().toMutableList()) { item ->
            CartManager.removeProduit(item.produit.id)
            updateUI()
        }
        rvPanier.adapter = adapter

        findViewById<MaterialButton>(R.id.btnValiderCommande).setOnClickListener {
            validerCommande()
        }

        updateUI()
    }

    private fun updateUI() {
        adapter.updateData(CartManager.getItems())
        txtTotal.text = String.format(Locale.FRANCE, "%.2f €", CartManager.getTotal())
    }

    private fun validerCommande() {
        val items = CartManager.getItems()
        if (items.isEmpty()) {
            Toast.makeText(this, "Votre panier est vide", Toast.LENGTH_SHORT).show()
            return
        }

        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        if (userId == -1) {
            Toast.makeText(this, "Veuillez vous connecter pour commander", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                var allSuccess = true
                for (item in items) {
                    val request = CommandeRequest(
                        idPersonne = userId,
                        idProduit = item.produit.id,
                        quantite = item.quantite,
                        prixUnitaire = item.produit.prix
                    )
                    val response = RetrofitClient.instance.commander(request)
                    if (!response.success) {
                        allSuccess = false
                    }
                }

                withContext(Dispatchers.Main) {
                    if (allSuccess) {
                        Toast.makeText(this@PanierActivity, "Commande validée avec succès !", Toast.LENGTH_LONG).show()
                        CartManager.clear()
                        finish()
                    } else {
                        Toast.makeText(this@PanierActivity, "Erreur lors de la validation de certains articles", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@PanierActivity, "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
