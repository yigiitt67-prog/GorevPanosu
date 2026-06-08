package com.example.gorevpanosu

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GorevAdapter(private val liste: List<Gorev>) : RecyclerView.Adapter<GorevAdapter.GorevVH>() {
    class GorevVH(v: View) : RecyclerView.ViewHolder(v) {
        val tvBaslik: TextView = v.findViewById(R.id.tvSatirBaslik)
        val rbZorluk: RatingBar = v.findViewById(R.id.rbSatirZorluk)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GorevVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_gorev, parent, false)
        return GorevVH(v)
    }

    override fun getItemCount(): Int = liste.size

    override fun onBindViewHolder(holder: GorevVH, position: Int) {
        val gorev = liste[position]
        holder.tvBaslik.text = gorev.baslik
        holder.rbZorluk.rating = gorev.zorluk

        // GÖREV 4: Örtük Niyet (Implicit Intent) ile Paylaşım Sistemi
        holder.itemView.setOnClickListener {
            val paylasMetni = "Görev: ${gorev.baslik} - Zorluk: ${gorev.zorluk.toInt()} Yıldız"

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, paylasMetni)
            }

            // Paylaşım penceresini (Chooser) açıyoruz
            val chooser = Intent.createChooser(intent, "Görevi Paylaş")
            holder.itemView.context.startActivity(chooser)
        }
    }
}