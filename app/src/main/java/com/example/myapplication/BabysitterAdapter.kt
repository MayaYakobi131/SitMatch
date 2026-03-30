package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView

class BabysitterAdapter(
    private var items: List<Babysitter>,
    private val onViewProfile: (Babysitter) -> Unit
) : RecyclerView.Adapter<BabysitterAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvCity: TextView = itemView.findViewById(R.id.tvCity)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val btnViewProfile: AppCompatButton = itemView.findViewById(R.id.btnViewProfile)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_babysitter, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val b = items[position]
        holder.tvName.text = b.name.ifBlank { "Unnamed babysitter" }
        holder.tvCity.text = b.city.ifBlank { "City not set" }
        holder.tvPrice.text = if (b.pricePerHour > 0) "₪ ${b.pricePerHour} / hour" else "Price not set"
        holder.btnViewProfile.setOnClickListener { onViewProfile(b) }
    }

    fun update(newItems: List<Babysitter>) {
        items = newItems
        notifyDataSetChanged()
    }
}