package com.example.ap4.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.R
import com.example.ap4.api.RetrofitClient
import com.example.ap4.models.Produit
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminManageProductsActivity : AppCompatActivity() {

    private lateinit var rvAdminProducts: RecyclerView
    private lateinit var adapter: AdminProductAdapter

    private val editProductLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            fetchProducts()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_manage_products)

        val toolbar = findViewById<Toolbar>(R.id.toolbarManageProducts)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        rvAdminProducts = findViewById(R.id.rvAdminProducts)
        rvAdminProducts.layoutManager = LinearLayoutManager(this)

        findViewById<FloatingActionButton>(R.id.fabAddProduct).setOnClickListener {
            val intent = Intent(this, AdminEditProductActivity::class.java)
            editProductLauncher.launch(intent)
        }

        fetchProducts()
    }

    private fun fetchProducts() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getAdminProduits()
                withContext(Dispatchers.Main) {
                    if (response.success && response.produits != null) {
                        adapter = AdminProductAdapter(response.produits.toMutableList(),
                            onDelete = { product -> confirmDelete(product) },
                            onEdit = { product -> openEditProduct(product) }
                        )
                        rvAdminProducts.adapter = adapter
                    } else {
                        Toast.makeText(this@AdminManageProductsActivity, response.message ?: "Erreur", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AdminManageProductsActivity, "Erreur : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun openEditProduct(product: Produit) {
        val intent = Intent(this, AdminEditProductActivity::class.java).apply {
            putExtra("PRODUCT_ID", product.id)
            putExtra("PRODUCT_NAME", product.nom)
            putExtra("PRODUCT_DESC", product.description)
            putExtra("PRODUCT_PRICE", product.prix)
            putExtra("PRODUCT_STOCK", product.stock)
            putExtra("PRODUCT_CAT", product.idCategorieProduit)
            putExtra("PRODUCT_IMAGE", product.image)
        }
        editProductLauncher.launch(intent)
    }

    private fun confirmDelete(product: Produit) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Supprimer le produit")
            .setMessage("Voulez-vous vraiment supprimer '${product.nom}' ?")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer") { _, _ ->
                deleteProduct(product)
            }
            .show()
    }

    private fun deleteProduct(product: Produit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.deleteProduit(product.id)
                withContext(Dispatchers.Main) {
                    if (response.success) {
                        Toast.makeText(this@AdminManageProductsActivity, "Produit supprimé", Toast.LENGTH_SHORT).show()
                        fetchProducts()
                    } else {
                        Toast.makeText(this@AdminManageProductsActivity, response.message ?: "Erreur", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AdminManageProductsActivity, "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
