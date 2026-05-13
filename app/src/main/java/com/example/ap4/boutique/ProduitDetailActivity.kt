package com.example.ap4.boutique

import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.bumptech.glide.Glide
import com.example.ap4.R
import com.example.ap4.api.RetrofitClient
import com.example.ap4.models.Produit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProduitDetailActivity : AppCompatActivity() {
    private var produitId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_produit_detail)

        // Toolbar pour le retour
        val toolbar = findViewById<Toolbar>(R.id.toolbarProduitDetail)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        produitId = intent.getIntExtra("PRODUIT_ID", -1)

        if (produitId != -1) {
            fetchProduitDetail(produitId)
        } else {
            Toast.makeText(this, "Produit introuvable", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun fetchProduitDetail(id: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getProduitById(id)
                withContext(Dispatchers.Main) {
                    if (response.success && response.produit != null) {
                        displayProduit(response.produit)
                    } else {
                        Toast.makeText(this@ProduitDetailActivity, response.message ?: "Erreur", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ProduitDetailActivity, "Erreur : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun displayProduit(produit: Produit) {
        findViewById<TextView>(R.id.txtDetailNom).text = produit.nom
        findViewById<TextView>(R.id.txtDetailPrix).text = "${String.format("%.2f", produit.prix)} €"
        findViewById<TextView>(R.id.txtDetailStock).text = "Stock : ${produit.stock}"
        findViewById<TextView>(R.id.txtDetailDescription).text = produit.description ?: "Aucune description."

        // Chargement de l'image
        val imgProduit = findViewById<ImageView>(R.id.imgDetailProduit)
        if (!produit.image.isNullOrEmpty()) {
            val path = if (produit.image.startsWith("/")) produit.image.substring(1) else produit.image
            val imageUrl = RetrofitClient.BASE_URL_ROOT + path
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .error(android.R.drawable.ic_menu_report_image)
                .into(imgProduit)
        }

        val btnCommander = findViewById<Button>(R.id.btnCommander)
        val sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPref.getString("user_email", null) != null

        if (produit.stock <= 0) {
            btnCommander.isEnabled = false
            btnCommander.text = "Rupture de stock"
        } else if (!isLoggedIn) {
            btnCommander.text = "Connectez-vous pour commander"
        }

        findViewById<Button>(R.id.btnAjouterPanier).setOnClickListener {
            CartManager.addProduit(produit)
            Toast.makeText(this, "${produit.nom} ajouté au panier", Toast.LENGTH_SHORT).show()
        }
    }
}
