package com.example.ap4.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.R
import com.example.ap4.models.Produit
import com.google.android.material.button.MaterialButton

class AdminProductAdapter(
    private val produits: MutableList<Produit>,
    private val onDelete: (Produit) -> Unit,
    private val onEdit: (Produit) -> Unit
) : RecyclerView.Adapter<AdminProductAdapter.AdminProductViewHolder>() {

    class AdminProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtAdminProductName)
        val txtPrice: TextView = view.findViewById(R.id.txtAdminProductPrice)
        val btnEdit: MaterialButton = view.findViewById(R.id.btnEditProduct)
        val btnDelete: MaterialButton = view.findViewById(R.id.btnDeleteProduct)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_product, parent, false)
        return AdminProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminProductViewHolder, position: Int) {
        val produit = produits[position]
        holder.txtName.text = produit.nom
        holder.txtPrice.text = "Prix : ${produit.prix}€"

        holder.btnEdit.setOnClickListener { onEdit(produit) }
        holder.btnDelete.setOnClickListener { onDelete(produit) }
    }

    override fun getItemCount() = produits.size
}
