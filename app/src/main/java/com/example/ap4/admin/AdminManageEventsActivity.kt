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
import com.example.ap4.models.Evenement
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminManageEventsActivity : AppCompatActivity() {

    private lateinit var rvAdminEvents: RecyclerView
    private lateinit var adapter: AdminEventAdapter

    private val editEventLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            fetchEvents()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_manage_events)

        val toolbar = findViewById<Toolbar>(R.id.toolbarManageEvents)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        rvAdminEvents = findViewById(R.id.rvAdminEvents)
        rvAdminEvents.layoutManager = LinearLayoutManager(this)



        fetchEvents()
    }

    private fun fetchEvents() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Utilisation de la nouvelle route admin
                val response = RetrofitClient.instance.getAdminEvenements()
                withContext(Dispatchers.Main) {
                    if (response.success && response.evenements != null) {
                        adapter = AdminEventAdapter(response.evenements.toMutableList(), 
                            onDelete = { event -> confirmDelete(event) },

                        )
                        rvAdminEvents.adapter = adapter
                    } else {
                        Toast.makeText(this@AdminManageEventsActivity, response.message ?: "Erreur de chargement", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AdminManageEventsActivity, "Erreur : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }



    private fun confirmDelete(event: Evenement) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Supprimer l'évènement")
            .setMessage("Voulez-vous vraiment supprimer '${event.titre}' ?")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer") { _, _ ->
                deleteEvent(event)
            }
            .show()
    }

    private fun deleteEvent(event: Evenement) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Utilisation de la nouvelle route POST pour la suppression
                val response = RetrofitClient.instance.deleteEvenement(event.id)
                withContext(Dispatchers.Main) {
                    if (response.success) {
                        Toast.makeText(this@AdminManageEventsActivity, "Évènement supprimé", Toast.LENGTH_SHORT).show()
                        fetchEvents()
                    } else {
                        Toast.makeText(this@AdminManageEventsActivity, response.message ?: "Erreur lors de la suppression", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@AdminManageEventsActivity, "Erreur réseau : ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
