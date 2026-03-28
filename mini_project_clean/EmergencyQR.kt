package com.example.emergencyqr

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

class EmergencyQR : AppCompatActivity() {

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_emergency_qr)

    val qrImageView = findViewById<ImageView>(R.id.qrImageView)

    val emergencyInfo = "Name: John Doe\nBlood Group: O+\nAllergies: None"

    val qrCodeWriter = QRCodeWriter()
    val bitMatrix = qrCodeWriter.encode(emergencyInfo, BarcodeFormat.QR_CODE, 512, 512)

    val width = bitMatrix.width
    val height = bitMatrix.height

    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

    for (x in 0 until width) {
        for (y in 0 until height) {
            bmp.setPixel(
                x,
                y,
                if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
            )
        }
    }

    qrImageView.setImageBitmap(bmp)
}
}