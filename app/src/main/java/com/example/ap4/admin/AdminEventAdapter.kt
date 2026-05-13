package com.example.ap4.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.R
import com.example.ap4.models.Evenement
import com.google.android.material.button.MaterialButton

class AdminEventAdapter(
    private val evenements: MutableList<Evenement>,
    private val onDelete: (Evenement) -> Unit
) : RecyclerView.Adapter<AdminEventAdapter.AdminEventViewHolder>() {

    class AdminEventViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTitle: TextView = view.findViewById(R.id.txtAdminEventTitle)
        val txtInfo: TextView = view.findViewById(R.id.txtAdminEventInfo)
        val btnDelete: MaterialButton = view.findViewById(R.id.btnDeleteEvent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminEventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_event, parent, false)
        return AdminEventViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminEventViewHolder, position: Int) {
        val evenement = evenements[position]
        holder.txtTitle.text = evenement.titre
        holder.txtInfo.text = "${evenement.lieu} - ${evenement.date}"

        holder.btnDelete.setOnClickListener { onDelete(evenement) }
    }

    override fun getItemCount() = evenements.size
}
