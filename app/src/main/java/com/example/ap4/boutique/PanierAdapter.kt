package com.example.ap4.boutique

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.ap4.R
import com.example.ap4.api.RetrofitClient
import java.util.Locale

class PanierAdapter(
    private val items: MutableList<CartManager.CartItem>,
    private val onDelete: (CartManager.CartItem) -> Unit
) : RecyclerView.Adapter<PanierAdapter.PanierViewHolder>() {

    class PanierViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.imgPanierItem)
        val txtNom: TextView = view.findViewById(R.id.txtPanierItemNom)
        val txtPrix: TextView = view.findViewById(R.id.txtPanierItemPrix)
        val txtQuantite: TextView = view.findViewById(R.id.txtPanierItemQuantite)
        val btnDelete: ImageButton = view.findViewById(R.id.btnRemovePanierItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanierViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_panier, parent, false)
        return PanierViewHolder(view)
    }

    override fun onBindViewHolder(holder: PanierViewHolder, position: Int) {
        val item = items[position]
        holder.txtNom.text = item.produit.nom
        holder.txtPrix.text = String.format(Locale.FRANCE, "%.2f €", item.produit.prix)
        holder.txtQuantite.text = "x${item.quantite}"

        if (!item.produit.image.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(RetrofitClient.BASE_URL_ROOT + item.produit.image)
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.img)
        }

        holder.btnDelete.setOnClickListener {
            onDelete(item)
        }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<CartManager.CartItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
