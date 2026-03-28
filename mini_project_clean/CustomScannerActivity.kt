package com.example.emergencyqr

import android.os.Bundle
import com.journeyapps.barcodescanner.CaptureActivity
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.ViewfinderView

class CustomScannerActivity : CaptureActivity() {

override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState)


val barcodeView = findViewById<DecoratedBarcodeView>(
    resources.getIdentifier("zxing_barcode_scanner", "id", packageName)
)

val viewFinder = barcodeView?.viewFinder as? ViewfinderView
viewFinder?.setLaserVisibility(false)
}
}
