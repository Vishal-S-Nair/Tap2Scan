package com.example.emergencyqr

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SearchResultsAdapter(
private val list: List<MedicalRecord>
) : RecyclerView.Adapter<SearchResultsAdapter.ViewHolder>() {

inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val nameTextView: TextView = itemView.findViewById(R.id.nameTextView)
    val idTextView: TextView = itemView.findViewById(R.id.idTextView)
}

override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
    val view = LayoutInflater.from(parent.context)
        .inflate(R.layout.search_result_item, parent, false)
    return ViewHolder(view)
}

override fun onBindViewHolder(holder: ViewHolder, position: Int) {
    val record = list[position]
    holder.nameTextView.text = record.name
    holder.nameTextView.setTextColor(Color.BLACK)

    holder.idTextView.text = """
        ID: ${record.patientId}
        Name:${record.name}
        DOB: ${record.dateOfBirth}
        Gender: ${record.gender}
        Blood: ${record.bloodGroup}

        Diseases: ${record.existingDiseases}
        Chronic: ${record.chronicConditions}
        Allergies: ${record.allergies}
        Medications: ${record.currentMedications}
        Mental Health: ${record.mentalHealth}
        Disability: ${record.disability}

        Emergency Contact 1: ${record.emergencyContact1}
        Relation: ${record.relationship1}
        Emergency Contact 2: ${record.emergencyContact2}
        Relation: ${record.relationship2}
    """.trimIndent()
    holder.idTextView.setTextColor(Color.BLACK)

    holder.itemView.setBackgroundColor(Color.WHITE)
}

override fun getItemCount(): Int = list.size
}