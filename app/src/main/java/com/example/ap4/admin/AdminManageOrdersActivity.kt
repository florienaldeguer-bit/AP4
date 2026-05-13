package com.example.ap4.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.R
import com.example.ap4.api.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminManageOrdersActivity : AppCompatActivity() {

    private lateinit var rvAdminOrders: RecyclerView
    private lateinit var adapter: AdminOrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_manage_orders)

        val toolbar = findViewById<Toolbar>(R.id.toolbarManageOrders)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        rvAdminOrders = findViewById(R.id.rvAdminOrders)
        rvAdminOrders.layoutManager = LinearLayoutManager(this)

        fetchOrders()
    }

    private fun fetchOrders() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getAdminCommandes()
                withContext(Dispatchers.Main) {
                    if (response.success && response.commandes != null) {
                        adapter = AdminOrderAdapter(response.commandes)
                        rvAdminOrders.adapter = adapter
                    } else {
                        Toast.makeText(this@AdminManageOrdersActivity, response.message ?: "Erreur", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AdminManageOrdersActivity, "Erreur : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
