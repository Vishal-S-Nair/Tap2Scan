package com.example.emergencyqr

data class MedicalRecord(
val patientId: String,
val name: String,
val dateOfBirth: String,
val gender: String,
val bloodGroup: String,
val existingDiseases: String,
val chronicConditions: String,
val allergies: String,
val currentMedications: String,
val mentalHealth: String,
val disability: String,
val emergencyContact1: String,
val relationship1: String,
val emergencyContact2: String,
val relationship2: String,
val lastUpdated: Long = System.currentTimeMillis()
)