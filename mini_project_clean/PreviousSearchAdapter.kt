package com.example.emergencyqr

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class PreviousSearchAdapter(
private val items: MutableList<String>,
private val onClick: (String) -> Unit
) : RecyclerView.Adapter<PreviousSearchAdapter.ViewHolder>() {

inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val searchId: TextView = itemView.findViewById(R.id.tvSearchId)
    val time: TextView = itemView.findViewById(R.id.tvTime)
    val deleteBtn: ImageView = itemView.findViewById(R.id.btnDelete)
}

override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
    val view = LayoutInflater.from(parent.context)
        .inflate(R.layout.item_previous_search, parent, false)
    return ViewHolder(view)
}

override fun onBindViewHolder(holder: ViewHolder, position: Int) {
    val item = items[position]

    holder.searchId.text = item

    val currentTime = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
        .format(java.util.Date())

    holder.time.text = "Searched on Today, $currentTime"

    holder.itemView.setOnClickListener {
        onClick(item)
    }

    holder.deleteBtn.setOnClickListener {
        val pos = holder.adapterPosition
        if (pos != RecyclerView.NO_POSITION) {
            items.removeAt(pos)
            notifyItemRemoved(pos)
            notifyItemRangeChanged(pos, items.size) // keeps list stable
        }
    }
}

override fun getItemCount(): Int = items.size
}