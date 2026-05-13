package com.example.ap4.boutique

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.R
import com.example.ap4.models.Produit
import java.util.Locale

class ProduitHomeAdapter(private val produits: List<Produit>) :
    RecyclerView.Adapter<ProduitHomeAdapter.ProduitViewHolder>() {

    class ProduitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNom: TextView = view.findViewById(R.id.txtNom)
        val txtPrix: TextView = view.findViewById(R.id.txtPrix)
        val btnVoir: Button = view.findViewById(R.id.btnDetailProduit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProduitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_produit, parent, false)
        return ProduitViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProduitViewHolder, position: Int) {
        val produit = produits[position]
        holder.txtNom.text = produit.nom
        holder.txtPrix.text = String.format(Locale.FRANCE, "%.2f €", produit.prix)
        
        holder.btnVoir.setOnClickListener {
            val intent = Intent(holder.itemView.context, ProduitDetailActivity::class.java)
            intent.putExtra("PRODUIT_ID", produit.id)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = produits.size
}
