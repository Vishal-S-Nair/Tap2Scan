package com.example.emergencyqr

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson

class MedicalDetailsActivity : AppCompatActivity() {

override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState)
setContentView(R.layout.activity_medical_details)

val json = intent.getStringExtra("data")

if (json == null) {
    finish()
    return
}

try {
    val m = Gson().fromJson(json, MedicalRecord::class.java)

    findViewById<TextView>(R.id.tvName).text = "Name: ${m.name}"
    findViewById<TextView>(R.id.tvDob).text = "DOB: ${m.dateOfBirth}"
    findViewById<TextView>(R.id.tvGender).text = "Gender: ${m.gender}"
    findViewById<TextView>(R.id.tvBlood).text = "Blood: ${m.bloodGroup}"

    findViewById<TextView>(R.id.tvDisease).text = "Diseases: ${m.existingDiseases}"
    findViewById<TextView>(R.id.tvChronic).text = "Chronic: ${m.chronicConditions}"
    findViewById<TextView>(R.id.tvAllergy).text = "Allergies: ${m.allergies}"
    findViewById<TextView>(R.id.tvMedication).text = "Medications: ${m.currentMedications}"
    findViewById<TextView>(R.id.tvMental).text = "Mental: ${m.mentalHealth}"
    findViewById<TextView>(R.id.tvDisability).text = "Disability: ${m.disability}"

    findViewById<TextView>(R.id.tvContact1).text = "Contact 1: ${m.emergencyContact1}"
    findViewById<TextView>(R.id.tvRelation).text = "Relation: ${m.relationship1}"
    findViewById<TextView>(R.id.tvContact2).text = "Contact 2: ${m.emergencyContact2}"
    findViewById<TextView>(R.id.tvRelation).text = "Relation: ${m.relationship2}"


} catch (e: Exception) {
    e.printStackTrace()
    finish()
}
}
}