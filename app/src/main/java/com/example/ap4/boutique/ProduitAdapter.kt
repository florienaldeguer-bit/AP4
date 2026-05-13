package com.example.ap4.boutique

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import com.example.ap4.R
import com.example.ap4.models.Produit
import java.util.Locale

class ProduitAdapter(context: Context, produits: List<Produit>) :
    ArrayAdapter<Produit>(context, 0, produits) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        var itemView = convertView
        if (itemView == null) {
            itemView = LayoutInflater.from(context).inflate(R.layout.item_produit, parent, false)
        }

        val produit = getItem(position)

        val txtNom = itemView!!.findViewById<TextView>(R.id.txtNom)
        val txtPrix = itemView.findViewById<TextView>(R.id.txtPrix)
        val btnDetail = itemView.findViewById<Button>(R.id.btnDetailProduit)

        txtNom.text = produit?.nom
        txtPrix.text = String.format(Locale.FRANCE, "%.2f €", produit?.prix ?: 0.0)

        if (produit != null && produit.stock <= 0) {
            txtPrix.append(" (Rupture)")
            txtPrix.setTextColor(Color.RED)
        } else {
            txtPrix.setTextColor(Color.parseColor("#28a745"))
        }

        btnDetail.setOnClickListener {
            val intent = Intent(context, ProduitDetailActivity::class.java)
            intent.putExtra("PRODUIT_ID", produit?.id)
            context.startActivity(intent)
        }

        return itemView
    }
}
