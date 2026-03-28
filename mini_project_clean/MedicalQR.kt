package com.example.emergencyqr

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter

data class MedicalQr(

val name: String,
val dob: String,
val gender: String,
val bloodGroup: String,


val existingDiseases: String?,
val chronicConditions: String?,
val allergies: String?,
val medications: String?,
val mentalHealth: String?,
val disability: String?,


val emergency1: String?,
val emergency2: String?,
val relationship: String?
) {

fun generateQrCode(size: Int = 512): Bitmap? {
val qrContent = buildString {
    append("=== Personal Info ===\n")
    append("Name: $name\n")
    append("DOB: $dob\n")
    append("Gender: $gender\n")
    append("Blood Group: $bloodGroup\n\n")

    append("=== Medical Profile ===\n")
    if (!existingDiseases.isNullOrEmpty()) append("Existing Diseases: $existingDiseases\n")
    if (!chronicConditions.isNullOrEmpty()) append("Chronic Conditions: $chronicConditions\n")
    if (!allergies.isNullOrEmpty()) append("Allergies: $allergies\n")
    if (!medications.isNullOrEmpty()) append("Current Medications: $medications\n")
    if (!mentalHealth.isNullOrEmpty()) append("Mental Health: $mentalHealth\n")
    if (!disability.isNullOrEmpty()) append("Disability: $disability\n\n")

    append("=== Emergency Contacts ===\n")
    if (!emergency1.isNullOrEmpty()) append("Contact 1: $emergency1\n")
    if (!emergency2.isNullOrEmpty()) append("Contact 2: $emergency2\n")
    if (!relationship.isNullOrEmpty()) append("Relationship: $relationship\n")
}

val writer = QRCodeWriter()
return try {
    val bitMatrix = writer.encode(qrContent, BarcodeFormat.QR_CODE, size, size)
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
    for (x in 0 until size) {
        for (y in 0 until size) {
            bmp.setPixel(x, y, if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
    }
    bmp
} catch (e: WriterException) {
    e.printStackTrace()
    null
}
}
}