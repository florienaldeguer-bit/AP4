package com.example.ap4.boutique

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.ap4.R
import com.example.ap4.api.RetrofitClient
import com.example.ap4.models.Produit
import java.util.Locale

class ProduitBoutiqueAdapter(private val produits: List<Produit>) :
    RecyclerView.Adapter<ProduitBoutiqueAdapter.ProduitViewHolder>() {

    class ProduitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNom: TextView = view.findViewById(R.id.txtNom)
        val txtPrix: TextView = view.findViewById(R.id.txtPrix)
        val txtStockBadge: TextView = view.findViewById(R.id.txtStockBadge)
        val btnVoir: Button = view.findViewById(R.id.btnDetailProduit)
        val btnAjouter: Button = view.findViewById(R.id.btnAjouterPanier)
        val imgProduit: ImageView = view.findViewById(R.id.imgProduit)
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
        
        // Chargement de l'image avec Glide
        val imageUrl = if (!produit.image.isNullOrEmpty()) {
            // Nettoyage de l'URL si nécessaire (enlever le / au début si présent car BASE_URL_ROOT finit par /)
            val path = if (produit.image.startsWith("/")) produit.image.substring(1) else produit.image
            RetrofitClient.BASE_URL_ROOT + path
        } else {
            null
        }

        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .error(android.R.drawable.ic_menu_report_image)
            .into(holder.imgProduit)

        // Gestion du badge stock
        if (produit.stock > 0) {
            holder.txtStockBadge.text = "En stock"
            holder.txtStockBadge.setBackgroundColor(Color.parseColor("#D1FAE5"))
            holder.txtStockBadge.setTextColor(Color.parseColor("#065F46"))
            holder.btnAjouter.isEnabled = true
        } else {
            holder.txtStockBadge.text = "Rupture"
            holder.txtStockBadge.setBackgroundColor(Color.parseColor("#FEE2E2"))
            holder.txtStockBadge.setTextColor(Color.parseColor("#991B1B"))
            holder.btnAjouter.isEnabled = false
        }

        // Action Voir article
        holder.btnVoir.setOnClickListener {
            val intent = Intent(holder.itemView.context, ProduitDetailActivity::class.java)
            intent.putExtra("PRODUIT_ID", produit.id)
            holder.itemView.context.startActivity(intent)
        }

        // Action Ajouter au panier
        holder.btnAjouter.setOnClickListener {
            CartManager.addProduit(produit)
            Toast.makeText(holder.itemView.context, "${produit.nom} ajouté au panier", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount() = produits.size
}
