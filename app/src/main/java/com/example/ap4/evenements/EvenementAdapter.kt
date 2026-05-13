package com.example.ap4.evenements

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.TextView
import com.example.ap4.R
import com.example.ap4.models.Evenement

class EvenementAdapter(context: Context, evenements: List<Evenement>) :
    ArrayAdapter<Evenement>(context, 0, evenements) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        var itemView = convertView
        if (itemView == null) {
            itemView = LayoutInflater.from(context).inflate(R.layout.item_evenement, parent, false)
        }

        val evenement = getItem(position)

        val txtTitre = itemView!!.findViewById<TextView>(R.id.txtTitre)
        val txtInfos = itemView.findViewById<TextView>(R.id.txtInfos)
        val btnDetail = itemView.findViewById<Button>(R.id.btnDetail)

        txtTitre.text = evenement?.titre
        txtInfos.text = "${evenement?.typeEvenement} - ${evenement?.lieu} - ${evenement?.date}"

        btnDetail.setOnClickListener {
            val intent = Intent(context, EvenementDetailActivity::class.java)
            intent.putExtra("EVENEMENT_ID", evenement?.id)
            context.startActivity(intent)
        }

        return itemView
    }
}
