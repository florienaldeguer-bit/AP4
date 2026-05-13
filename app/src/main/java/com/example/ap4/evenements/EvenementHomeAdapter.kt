package com.example.ap4.evenements

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.ap4.R
import com.example.ap4.models.Evenement

class EvenementHomeAdapter(private val evenements: List<Evenement>) :
    RecyclerView.Adapter<EvenementHomeAdapter.EvenementViewHolder>() {

    class EvenementViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTitre: TextView = view.findViewById(R.id.txtTitre)
        val txtInfos: TextView = view.findViewById(R.id.txtInfos)
        val btnVoir: Button = view.findViewById(R.id.btnDetail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EvenementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_evenement, parent, false)
        return EvenementViewHolder(view)
    }

    override fun onBindViewHolder(holder: EvenementViewHolder, position: Int) {
        val evenement = evenements[position]
        holder.txtTitre.text = evenement.titre
        
        // On nettoie l'heure pour n'afficher que les 5 premiers caractères (ex: 21:30)
        val heureSimple = evenement.heureDebut?.take(5) ?: ""
        holder.txtInfos.text = "${evenement.lieu} • $heureSimple"
        
        holder.btnVoir.setOnClickListener {
            val intent = Intent(holder.itemView.context, EvenementDetailActivity::class.java)
            intent.putExtra("EVENEMENT_ID", evenement.id)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = evenements.size
}
