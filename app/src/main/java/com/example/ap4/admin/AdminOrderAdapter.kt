package com.example.ap4.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.R
import com.example.ap4.models.Commande

class AdminOrderAdapter(
    private val commandes: List<Commande>
) : RecyclerView.Adapter<AdminOrderAdapter.AdminOrderViewHolder>() {

    class AdminOrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtId: TextView = view.findViewById(R.id.txtAdminOrderId)
        val txtClient: TextView = view.findViewById(R.id.txtAdminOrderClient)
        val txtDate: TextView = view.findViewById(R.id.txtAdminOrderDate)
        val txtStatus: TextView = view.findViewById(R.id.txtAdminOrderStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminOrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_order, parent, false)
        return AdminOrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminOrderViewHolder, position: Int) {
        val commande = commandes[position]
        holder.txtId.text = "Commande #${commande.id}"
        holder.txtClient.text = "Client : ${commande.nomClient} ${commande.prenomClient}"
        holder.txtDate.text = "Date : ${commande.dateCommande}"
        holder.txtStatus.text = "Statut : ${commande.statut}"
    }

    override fun getItemCount() = commandes.size
}
