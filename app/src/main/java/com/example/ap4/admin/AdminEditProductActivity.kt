package com.example.ap4.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.ap4.R
import com.example.ap4.api.RetrofitClient
import com.example.ap4.models.Produit
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminEditProductActivity : AppCompatActivity() {

    private var productId: Int? = null
    private lateinit var etName: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var etPrice: TextInputEditText
    private lateinit var etStock: TextInputEditText
    private lateinit var etCategory: TextInputEditText
    private lateinit var etImage: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_edit_product)

        val toolbar = findViewById<Toolbar>(R.id.toolbarEditProduct)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        etName = findViewById(R.id.etProductName)
        etDescription = findViewById(R.id.etProductDescription)
        etPrice = findViewById(R.id.etProductPrice)
        etStock = findViewById(R.id.etProductStock)
        etCategory = findViewById(R.id.etProductCategory)
        etImage = findViewById(R.id.etProductImage)

        if (intent.hasExtra("PRODUCT_ID")) {
            productId = intent.getIntExtra("PRODUCT_ID", -1)
            etName.setText(intent.getStringExtra("PRODUCT_NAME"))
            etDescription.setText(intent.getStringExtra("PRODUCT_DESC"))
            etPrice.setText(intent.getDoubleExtra("PRODUCT_PRICE", 0.0).toString())
            etStock.setText(intent.getIntExtra("PRODUCT_STOCK", 0).toString())
            etCategory.setText(intent.getIntExtra("PRODUCT_CAT", 0).toString())
            etImage.setText(intent.getStringExtra("PRODUCT_IMAGE"))
            
            toolbar.title = "Modifier le produit"
        } else {
            toolbar.title = "Nouveau produit"
        }

        findViewById<MaterialButton>(R.id.btnSaveProduct).setOnClickListener {
            saveProduct()
        }
    }

    private fun saveProduct() {
        val name = etName.text.toString()
        val desc = etDescription.text.toString()
        val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0
        val stock = etStock.text.toString().toIntOrNull() ?: 0
        val category = etCategory.text.toString().toIntOrNull() ?: 0
        val image = etImage.text.toString()

        if (name.isEmpty()) {
            Toast.makeText(this, "Veuillez entrer un nom", Toast.LENGTH_SHORT).show()
            return
        }

        val product = Produit(
            id = productId ?: 0,
            nom = name,
            description = desc,
            prix = price,
            stock = stock,
            idCategorieProduit = category,
            image = if (image.isEmpty()) null else image
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = if (productId == null) {
                    RetrofitClient.instance.createProduit(product)
                } else {
                    RetrofitClient.instance.updateProduit(productId!!, product)
                }

                withContext(Dispatchers.Main) {
                    if (response.success) {
                        Toast.makeText(this@AdminEditProductActivity, "Produit enregistré", Toast.LENGTH_SHORT).show()
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        Toast.makeText(this@AdminEditProductActivity, response.message ?: "Erreur", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AdminEditProductActivity, "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
