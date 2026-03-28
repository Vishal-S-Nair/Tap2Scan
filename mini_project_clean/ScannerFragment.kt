package com.example.emergencyqr

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.gson.Gson
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class ScannerFragment : Fragment(R.layout.fragment_scanner) {


private val barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
if (result.contents != null) {

    val scannedData = result.contents


    handleScannedData(scannedData)

} else {
    Toast.makeText(requireContext(), "Scan Cancelled", Toast.LENGTH_SHORT).show()
}
}


private val permissionLauncher =
registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    if (granted) {
        startScanner()
    } else {
        Toast.makeText(requireContext(), "Camera permission denied", Toast.LENGTH_SHORT).show()
    }
}

override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
super.onViewCreated(view, savedInstanceState)


if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
    == PackageManager.PERMISSION_GRANTED
) {
    startScanner()
} else {
    permissionLauncher.launch(Manifest.permission.CAMERA)
}
}

private fun startScanner() {
val options = ScanOptions()
options.setPrompt("Scan Medical QR Code")
options.setBeepEnabled(true)
options.setOrientationLocked(true)
options.setCaptureActivity(CustomScannerActivity::class.java)

barcodeLauncher.launch(options)
}


private fun handleScannedData(data: String) {
try {

    val medical = Gson().fromJson(data, MedicalRecord::class.java)


    val intent = Intent(requireContext(), MedicalDetailsActivity::class.java)
    intent.putExtra("data", data)
    startActivity(intent)

} catch (e: Exception) {
    Toast.makeText(requireContext(), "Invalid QR Code", Toast.LENGTH_SHORT).show()
}
}
}