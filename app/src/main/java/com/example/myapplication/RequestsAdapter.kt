package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RequestsAdapter(
    private var items: List<Request>,
    private val mode: Mode = Mode.PARENT,
    private val onApprove: ((Request) -> Unit)? = null,
    private val onDecline: ((Request) -> Unit)? = null
) : RecyclerView.Adapter<RequestsAdapter.VH>() {

    enum class Mode { PARENT, BABYSITTER }

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvRequestTitle)
        val tvDetails: TextView = itemView.findViewById(R.id.tvRequestDetails)
        val tvStatus: TextView = itemView.findViewById(R.id.tvRequestStatus)

        val actions: View = itemView.findViewById(R.id.layoutActions)
        val btnApprove: View = itemView.findViewById(R.id.btnApprove)
        val btnDecline: View = itemView.findViewById(R.id.btnDecline)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_request, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.tvTitle.text = if (mode == Mode.PARENT) {
            "Request to ${item.babysitterName}"
        } else {
            val who = item.parentName.ifBlank {
                if (item.parentEmail.isNotBlank()) item.parentEmail else item.parentUid
            }
            "Request from $who"
        }

        val scheduleLine =
            if (item.requestDate.isNotBlank() || item.fromHour.isNotBlank() || item.toHour.isNotBlank()) {
                "\nDate: ${item.requestDate}\nHours: ${item.fromHour} - ${item.toHour}"
            } else {
                ""
            }

        val kidsLine = if (mode == Mode.BABYSITTER && item.kidsCount > 0) {
            val ages = item.kidsAgesText.ifBlank { "?" }
            "\nKids: ${item.kidsCount} (ages: $ages)"
        } else {
            ""
        }

        holder.tvDetails.text = item.details + scheduleLine + kidsLine
        holder.tvStatus.text = "Status: ${item.status}"

        val showActions = (mode == Mode.BABYSITTER && item.status.equals("Pending", ignoreCase = true))
        holder.actions.visibility = if (showActions) View.VISIBLE else View.GONE

        holder.btnApprove.setOnClickListener { onApprove?.invoke(item) }
        holder.btnDecline.setOnClickListener { onDecline?.invoke(item) }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: List<Request>) {
        items = newItems
        notifyDataSetChanged()
    }
}